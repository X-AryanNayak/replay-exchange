"""Integration assertions for trading clients against the isolated simulator used by the wire suite."""

import time
from urllib.error import HTTPError
from urllib.request import Request, urlopen


def verify_trading(request, wait, start):
    """Exercise all four clients, adaptive fill evidence, preflight validation and clock-driven TWAP."""

    def trade(
        session,
        action="NEW",
        original=None,
        price="99",
        quantity=25,
        side="1",
        price_type="LIMIT",
    ):
        """Submit a request and wait for its verification result."""
        order = request(
            19083,
            "/api/trading/orders",
            {
                "session": session,
                "symbol": "TCS",
                "side": side,
                "quantity": quantity,
                "action": action,
                "originalId": original,
                "priceType": price_type,
                "price": price,
                "lifetime": "DAY",
            },
        )
        state = wait(
            19083,
            "/api/verification",
            lambda value: any(
                item["id"] == order["id"] and item["status"] != "WAITING"
                for item in value["orders"]
            ),
        )
        actual = next(item for item in state["orders"] if item["id"] == order["id"])
        assert actual["status"] == "PASS", actual
        return actual

    for session in ("Sa", "Re", "Ga", "Ma"):
        placed = trade(session)
        replaced = trade(session, "REPLACE", placed["clientId"], "98", 20)
        trade(session, "CANCEL", replaced["clientId"], quantity=20)
        history = wait(
            19081,
            "/api/fix/search?q=" + placed["clientId"],
            lambda rows: bool(rows) and rows[0]["state"]["ordStatus"] == ord("4"),
        )[0]
        metadata = history["metadata"]
        assert str(metadata["price"]) == "9800", metadata
        assert metadata["ordType"] == "2" and metadata["tif"] == "0", metadata
        assert str(metadata["qty"]) == "20", metadata
        trade(session, price=None, quantity=1, price_type="MARKET")
    trade("Ga", price="100", quantity=5, side="2")
    partial = trade("Ma", price=None, quantity=8, price_type="MARKET")
    assert any(report.get("14") == "5" for report in partial["returned"]), partial
    before = request(19083, "/api/verification")["sent"]
    for symbol, price in [("NOT_SELECTED", "100"), ("TCS", "100.01")]:
        try:
            request(
                19083,
                "/api/trading/orders",
                {
                    "session": "Sa",
                    "symbol": symbol,
                    "side": "1",
                    "quantity": 1,
                    "action": "NEW",
                    "priceType": "LIMIT",
                    "price": price,
                    "lifetime": "DAY",
                },
            )
            raise AssertionError("Invalid manual input was sent")
        except HTTPError as error:
            assert error.code == 400
    assert request(19083, "/api/verification")["sent"] == before
    parent = request(
        19083,
        "/api/trading/twap",
        {
            "order": {
                "session": "Ga",
                "symbol": "TCS",
                "side": "1",
                "quantity": 7,
                "action": "NEW",
                "priceType": "LIMIT",
                "price": "99",
                "lifetime": "DAY",
            },
            "start": start + 1000,
            "end": start + 121000,
        },
    )
    request(19080, "/api/control/freeze", {})
    time.sleep(0.4)
    assert (
        next(
            job
            for job in request(19083, "/api/trading")["algorithms"]
            if job["id"] == parent["id"]
        )["children"]
        == []
    )
    request(19080, "/api/control/unfreeze", {})
    request(19080, "/api/control/step?ticks=10", {})
    wait(
        19083,
        "/api/trading",
        lambda value: len(value["algorithms"][0]["children"]) == 1,
    )
    request(19080, "/api/control/step?ticks=600", {})
    completed = wait(
        19083,
        "/api/trading",
        lambda value: value["algorithms"][0]["status"] in ("SUBMITTED", "FAILED"),
    )["algorithms"][0]
    assert completed["status"] == "SUBMITTED" and completed["submittedQuantity"] == 7, (
        completed
    )
    evidence = request(19083, "/api/verification")["orders"]
    children = [
        next(order for order in evidence if order["id"] == identity)
        for identity in completed["children"]
    ]
    assert [int(child["sent"]["38"]) for child in children] == [4, 3], children
    stopped = request(
        19083,
        "/api/trading/twap",
        {
            "order": {
                "session": "Ma",
                "symbol": "TCS",
                "side": "2",
                "quantity": 2,
                "action": "NEW",
                "priceType": "LIMIT",
                "price": "101",
                "lifetime": "DAY",
            },
            "start": start + 100000,
            "end": start + 200000,
        },
    )
    with urlopen(
        Request(
            f"http://127.0.0.1:19083/api/trading/twap/{stopped['id']}/stop",
            b"",
            method="POST",
        )
    ) as response:
        assert response.status == 200
    request(19080, "/api/control/step?ticks=500", {})
    time.sleep(0.4)
    stopped = next(
        job
        for job in request(19083, "/api/trading")["algorithms"]
        if job["id"] == stopped["id"]
    )
    assert stopped["status"] == "STOPPED" and not stopped["children"]
