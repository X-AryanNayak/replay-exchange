package com.replayexchange.common.codec;

/**
 * Stable bit assignments shared by the gateway and engine; FIX characters are not bit positions.
 */
public final class ExecutionInstructions {
  public static final String CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcde";

  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private ExecutionInstructions() {}

  /**
   * Resolve a wire character to its protocol bit.
   *
   * @param character FIX ExecInst character
   * @return bit mask
   * @throws IllegalArgumentException unknown character
   */
  public static long bit(char character) {
    int index = CHARACTERS.indexOf(character);
    if (index < 0) throw new IllegalArgumentException("Unknown ExecInst: " + character);
    return 1L << index;
  }

  /**
   * Test a flag without allocating.
   *
   * @param flags encoded mask
   * @param character flag
   * @return present
   */
  public static boolean has(long flags, char character) {
    return (flags & bit(character)) != 0;
  }

  /**
   * Compute stable account identity from configured ASCII text.
   *
   * @param account configured account
   * @return positive FNV-1a identifier; gateway must check collisions at startup
   */
  public static long accountId(String account) {
    long hash = 0xcbf29ce484222325L;
    for (int index = 0; index < account.length(); index++) {
      hash ^= account.charAt(index);
      hash *= 0x100000001b3L;
    }
    return hash & Long.MAX_VALUE;
  }
}
