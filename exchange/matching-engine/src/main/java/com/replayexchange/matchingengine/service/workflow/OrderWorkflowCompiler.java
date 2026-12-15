package com.replayexchange.matchingengine.service.workflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.matchingengine.config.EngineConfiguration;
import java.util.*;

/**
 * Resolves all registered classes and YAML profiles once; matching uses a collision-free flat
 * array.
 */
public final class OrderWorkflowCompiler {
  public static final int TABLE_SIZE = 8192;

  /**
   * Compile enabled compositions and reject unknown IDs, missing roles or conflicting slots.
   *
   * @param configuration parsed startup facts
   * @param validators discovered validators
   * @param behaviors discovered behaviors
   * @return immutable plan table
   */
  public OrderWorkflow[] compile(
      EngineConfiguration configuration,
      List<OrderValidator> validators,
      List<OrderLifecycleBehavior> behaviors) {
    Map<String, OrderValidator> validatorsById = new HashMap<>();
    for (OrderValidator validator : validators)
      if (validatorsById.put(validator.id(), validator) != null)
        throw new IllegalArgumentException("Duplicate validator: " + validator.id());
    Map<String, OrderLifecycleBehavior> behaviorsById = new HashMap<>();
    for (OrderLifecycleBehavior behavior : behaviors)
      if (behaviorsById.put(behavior.id(), behavior) != null)
        throw new IllegalArgumentException("Duplicate behavior: " + behavior.id());
    List<OrderValidator> ordered = new ArrayList<>();
    for (JsonNode id : configuration.profiles.path("validators")) {
      OrderValidator validator = validatorsById.get(id.asText());
      if (validator == null)
        throw new IllegalArgumentException("Missing validator: " + id.asText());
      ordered.add(validator);
    }
    ordered.sort(Comparator.comparing(OrderValidator::gate));
    for (JsonNode row : configuration.profiles.path("profiles"))
      for (JsonNode id : row.path("use"))
        if (!behaviorsById.containsKey(id.asText()))
          throw new IllegalArgumentException("Missing behavior: " + id.asText());
    OrderWorkflow[] table = new OrderWorkflow[TABLE_SIZE];
    for (int command : new int[] {1, 3})
      for (int type = 0; type < 128; type++)
        for (int tif = '0'; tif <= '7'; tif++)
          if (configuration.any(type, tif))
            table[key(command, type, tif)] =
                plan(configuration, ordered, behaviorsById, command, type, tif);
    for (int command : new int[] {2, 4, 6})
      table[key(command, 0, '0')] = plan(configuration, ordered, behaviorsById, command, 0, '0');
    return table;
  }

  /**
   * Build one plan in source profile order and verify exclusive slots.
   *
   * @param config startup facts
   * @param validators gate order
   * @param registry discovered behavior map
   * @param command binary command
   * @param type order type
   * @param tif TIF
   * @return compiled composition
   */
  private OrderWorkflow plan(
      EngineConfiguration config,
      List<OrderValidator> validators,
      Map<String, OrderLifecycleBehavior> registry,
      int command,
      int type,
      int tif) {
    List<OrderWorkflow.Selection> selections = new ArrayList<>();
    Set<BehaviorCategory> slots = new HashSet<>();
    int message =
        switch (command) {
          case 1 -> 'D';
          case 2 -> 'F';
          case 3 -> 'G';
          case 4 -> 'H';
          case 6 -> 'Q';
          default -> 0;
        };
    for (JsonNode row : config.profiles.path("profiles")) {
      JsonNode when = row.path("when");
      if (!matches(when, "msg-type", message)
          || !matches(when, "ord-type", type)
          || !matches(when, "tif", tif)) continue;
      // Non-trading handlers must not inherit display/constraint profiles intended for new/replace.
      if (type == 0
          && (when.has("exec-inst")
              || when.has("present")
              || when.has("tif")
              || when.has("ord-type"))) continue;
      long flags = 0, presence = 0;
      for (JsonNode flag : when.path("exec-inst"))
        flags |= ExecutionInstructions.bit((char) EngineConfiguration.character(flag));
      for (JsonNode field : when.path("present"))
        presence |=
            switch (field.asText()) {
              case "max-floor" -> 4;
              case "min-qty" -> 8;
              default -> throw new IllegalArgumentException("Unknown presence predicate");
            };
      for (JsonNode id : row.path("use")) {
        OrderLifecycleBehavior behavior = registry.get(id.asText());
        if (behavior.slot() != BehaviorCategory.CONSTRAINT && !slots.add(behavior.slot()))
          throw new IllegalArgumentException(
              "Conflicting slot " + behavior.slot() + " in " + type + "/" + tif);
        selections.add(new OrderWorkflow.Selection(behavior, flags, presence));
      }
    }
    if (!slots.contains(BehaviorCategory.HANDLER)
        || (type != 0
            && (!slots.contains(BehaviorCategory.PRICING)
                || !slots.contains(BehaviorCategory.TIME_IN_FORCE)
                || !slots.contains(BehaviorCategory.MATCHER))))
      throw new IllegalArgumentException(
          "Incomplete composition: " + command + "/" + type + "/" + tif);
    return new OrderWorkflow(
        validators.toArray(OrderValidator[]::new),
        selections.toArray(OrderWorkflow.Selection[]::new));
  }

  /**
   * Match a literal profile axis, treating absent axes as wildcards.
   *
   * @param when profile predicate
   * @param name axis
   * @param value ASCII
   * @return matches
   */
  private static boolean matches(JsonNode when, String name, int value) {
    if (!when.has(name)) return true;
    for (JsonNode allowed : when.path(name))
      if (EngineConfiguration.character(allowed) == value) return true;
    return false;
  }

  /**
   * Pack bounded axes without truncating ASCII bits or modifier masks.
   *
   * @param command command code
   * @param type ASCII order type
   * @param tif ASCII TIF
   * @return flat index or -1
   */
  public static int key(int command, int type, int tif) {
    if (command < 1 || command > 6 || type < 0 || type >= 128 || tif < '0' || tif > '7') return -1;
    return command * 1024 + type * 8 + tif - '0';
  }
}
