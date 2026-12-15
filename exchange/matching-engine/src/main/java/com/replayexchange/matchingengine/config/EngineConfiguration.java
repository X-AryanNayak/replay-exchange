package com.replayexchange.matchingengine.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.common.config.ConfigurationFiles;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/** Compiles version/segment/order compatibility and session facts into primitive startup tables. */
public final class EngineConfiguration {
  public final JsonNode profiles;
  private final boolean[][][] isAllowedByCombination = new boolean[2][3][1024];
  private final int[] versions = new int[11], stpPolicies = new int[11];
  private final long[][] accountsBySession = new long[11][];
  private final boolean[] isAdminBySession = new boolean[11];
  private final JsonNode modifiers;
  private final long supportedFlags, v44Flags, adminFlags, pegFlags;
  private final long[] incompatibleGroups;
  private final boolean[] isPostOnlyAllowed, isDisclosureAllowed;
  private final int aonExcludedTifs, minQtyExcludedTifs, trailingExcludedTifs;
  public static final int NONE = 0, CANCEL_NEWEST = 1, CANCEL_OLDEST = 2, DECREMENT_AND_CANCEL = 3;

  /**
   * Read all facts once; fail before allocating books if sessions or YAML are invalid.
   *
   * @param directory shared YAML root
   * @throws IOException unreadable configuration
   */
  public EngineConfiguration(Path directory) throws IOException {
    ConfigurationFiles files = new ConfigurationFiles(directory);
    JsonNode matrix = files.read("compat-matrix.yml");
    profiles = files.read("order-profiles.yml");
    modifiers = matrix.path("modifiers");
    for (JsonNode row : matrix.path("rows"))
      if (row.path("enabled").asBoolean())
        for (JsonNode version : row.path("versions"))
          for (JsonNode segment : row.path("segments"))
            for (JsonNode tif : row.path("tifs")) {
              int type = character(row.path("ord-type")),
                  time = character(tif) - '0',
                  segmentCode =
                      switch (segment.asText()) {
                        case "CASH" -> 0;
                        case "FUT" -> 1;
                        case "OPT" -> 2;
                        default -> throw new IllegalArgumentException("Unknown segment");
                      };
              if (time < 0 || time > 7 || type >= 128)
                throw new IllegalArgumentException("Invalid compatibility key");
              isAllowedByCombination[version.asText().equals("4.2") ? 0 : 1][segmentCode][
                      type * 8 + time] =
                  true;
            }
    JsonNode flags = modifiers.path("exec-inst");
    supportedFlags = mask(flags.path("supported")) | mask(flags.path("stored-no-op"));
    v44Flags = mask(flags.path("v44-only"));
    adminFlags = mask(flags.path("admin-only"));
    pegFlags = mask(modifiers.path("peg").path("exactly-one"));
    incompatibleGroups = new long[flags.path("mutually-exclusive").size()];
    int groupIndex = 0;
    for (JsonNode group : flags.path("mutually-exclusive"))
      incompatibleGroups[groupIndex++] = mask(group);
    isPostOnlyAllowed = compileRule(modifiers.path("post-only"));
    isDisclosureAllowed = compileRule(modifiers.path("max-floor"));
    aonExcludedTifs = tifMask(modifiers.path("all-or-none").path("excluded-tifs"));
    minQtyExcludedTifs = tifMask(modifiers.path("min-qty").path("excluded-tifs"));
    trailingExcludedTifs = tifMask(modifiers.path("trailing-peg").path("excluded-tifs"));
    Set<String> names = new HashSet<>();
    Set<String> compIds = new HashSet<>();
    Map<Long, String> accountNamesById = new HashMap<>();
    for (JsonNode session : files.read("fix-sessions.yml").path("fix").path("sessions")) {
      int id = session.path("id").asInt();
      String version = session.path("fix-version").asText();
      if (id < 1
          || id > 10
          || versions[id] != 0
          || !Set.of("4.2", "4.4").contains(version)
          || !names.add(session.path("name").asText())
          || !compIds.add(
              version
                  + ":"
                  + session.path("sender-comp-id").asText()
                  + ":"
                  + session.path("target-comp-id").asText()))
        throw new IllegalArgumentException("Duplicate or invalid FIX session");
      versions[id] = version.equals("4.2") ? 42 : 44;
      isAdminBySession[id] = session.path("is-admin").asBoolean(false);
      stpPolicies[id] =
          switch (session.path("stp-policy").asText()) {
            case "NONE" -> NONE;
            case "CANCEL_NEWEST" -> CANCEL_NEWEST;
            case "CANCEL_OLDEST" -> CANCEL_OLDEST;
            case "DECREMENT_AND_CANCEL" -> DECREMENT_AND_CANCEL;
            default -> throw new IllegalArgumentException("Unknown STP policy");
          };
      accountsBySession[id] = new long[session.path("accounts").size()];
      int index = 0;
      for (JsonNode account : session.path("accounts")) {
        String name = account.asText();
        long key = ExecutionInstructions.accountId(name);
        String old = accountNamesById.putIfAbsent(key, name);
        if (old != null && !old.equals(name))
          throw new IllegalArgumentException("Account hash collision");
        accountsBySession[id][index++] = key;
      }
    }
  }

  /**
   * Parse one explicit FIX character.
   *
   * @param node quoted YAML scalar
   * @return character
   */
  public static int character(JsonNode node) {
    String value = node.asText();
    if (value.length() != 1)
      throw new IllegalArgumentException("Expected one FIX character: " + value);
    return value.charAt(0);
  }

  /**
   * Compile an ExecInst list.
   *
   * @param values character array
   * @return bits
   */
  private static long mask(JsonNode values) {
    long mask = 0;
    for (JsonNode value : values) mask |= ExecutionInstructions.bit((char) character(value));
    return mask;
  }

  /**
   * Resolve configured version; negative system accounts use canonical 4.4.
   *
   * @param session owner
   * @return 42,44 or zero for unknown
   */
  public int version(int session) {
    return session < 0 ? 44 : session <= 10 ? versions[session] : 0;
  }

  /**
   * Validate account identity.
   *
   * @param session owner
   * @param account positive configured hash or negative system account
   * @return allowed
   */
  public boolean accountAllowed(int session, long account) {
    if (session < 0) return account == session;
    if (session < 1 || session > 10 || accountsBySession[session] == null) return false;
    for (long permitted : accountsBySession[session]) if (permitted == account) return true;
    return false;
  }

  /**
   * Resolve self-match action after per-order overrides.
   *
   * @param session incoming owner
   * @param flags ExecInst mask
   * @return policy
   */
  public int stp(int session, long flags) {
    if (session < 0 || ExecutionInstructions.has(flags, 'B')) return NONE;
    if (ExecutionInstructions.has(flags, 'A')) return CANCEL_NEWEST;
    return stpPolicies[session];
  }

  /**
   * Test base combination.
   *
   * @param version 42/44
   * @param segment table segment
   * @param type ASCII
   * @param tif ASCII
   * @return enabled
   */
  public boolean allowed(int version, int segment, int type, int tif) {
    return (version == 42 || version == 44)
        && segment >= 0
        && segment < 3
        && type >= 0
        && type < 128
        && tif >= '0'
        && tif <= '7'
        && isAllowedByCombination[version == 42 ? 0 : 1][segment][type * 8 + tif - '0'];
  }

  /**
   * Test whether any version/segment enables this plan.
   *
   * @param type ASCII
   * @param tif ASCII
   * @return needs compilation
   */
  public boolean any(int type, int tif) {
    for (int version : new int[] {42, 44})
      for (int segment = 0; segment < 3; segment++)
        if (allowed(version, segment, type, tif)) return true;
    return false;
  }

  /**
   * Apply data-driven modifier exclusions, version constraints and privilege requirements.
   *
   * @param context command
   * @param segment instrument segment
   * @return valid combination
   */
  public boolean modifiersAllowed(OrderProcessingContext context, int segment) {
    long flags = context.flags;
    if ((flags & ~supportedFlags) != 0
        || (context.version == 42 && (flags & v44Flags) != 0)
        || ((flags & adminFlags) != 0
            && (context.sessionId > 0 && !isAdminBySession[context.sessionId]))) return false;
    for (long group : incompatibleGroups) if (Long.bitCount(flags & group) > 1) return false;
    int key = context.ordType * 8 + context.tif - '0';
    if (context.ordType == 'P' && Long.bitCount(flags & pegFlags) != 1) return false;
    if (context.ordType != 'P' && (flags & pegFlags) != 0) return false;
    // A future trailing trigger must not park an order whose TIF requires immediate completion.
    if (ExecutionInstructions.has(flags, 'a')
        && (trailingExcludedTifs & (1 << (context.tif - '0'))) != 0) return false;
    if (ExecutionInstructions.has(flags, '6') && !isPostOnlyAllowed[key]) return false;
    if (context.has(OptionalOrderFields.MAX_FLOOR)
        && (segment != 0 || !isDisclosureAllowed[key] || ExecutionInstructions.has(flags, 'G')))
      return false;
    if (ExecutionInstructions.has(flags, 'G')
        && ((aonExcludedTifs & (1 << (context.tif - '0'))) != 0
            || context.has(OptionalOrderFields.MAX_FLOOR)
            || context.has(OptionalOrderFields.MIN_QTY))) return false;
    return !context.has(OptionalOrderFields.MIN_QTY)
        || ((minQtyExcludedTifs & (1 << (context.tif - '0'))) == 0
            && !ExecutionInstructions.has(flags, 'G'));
  }

  /**
   * Compile modifier type/TIF facts outside matching.
   *
   * @param rule YAML row
   * @return flat bitmap
   */
  private static boolean[] compileRule(JsonNode rule) {
    boolean[] result = new boolean[1024];
    for (JsonNode type : rule.path("ord-types"))
      for (JsonNode tif : rule.path("tifs"))
        result[character(type) * 8 + character(tif) - '0'] = true;
    return result;
  }

  /**
   * Compile a TIF exclusion set.
   *
   * @param values quoted characters
   * @return eight-bit mask
   */
  private static int tifMask(JsonNode values) {
    int result = 0;
    for (JsonNode value : values) result |= 1 << (character(value) - '0');
    return result;
  }
}
