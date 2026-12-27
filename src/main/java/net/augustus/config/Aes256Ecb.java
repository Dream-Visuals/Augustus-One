package net.augustus.config;

import java.util.Arrays;

public final class Aes256Ecb {
   private static final int BLOCK_SIZE = 16;
   private static final int ROUNDS = 14;
   private static final int[] SBOX = new int[]{
      99,
      124,
      119,
      123,
      242,
      107,
      111,
      197,
      48,
      1,
      103,
      43,
      254,
      215,
      171,
      118,
      202,
      130,
      201,
      125,
      250,
      89,
      71,
      240,
      173,
      212,
      162,
      175,
      156,
      164,
      114,
      192,
      183,
      253,
      147,
      38,
      54,
      63,
      247,
      204,
      52,
      165,
      229,
      241,
      113,
      216,
      49,
      21,
      4,
      199,
      35,
      195,
      24,
      150,
      5,
      154,
      7,
      18,
      128,
      226,
      235,
      39,
      178,
      117,
      9,
      131,
      44,
      26,
      27,
      110,
      90,
      160,
      82,
      59,
      214,
      179,
      41,
      227,
      47,
      132,
      83,
      209,
      0,
      237,
      32,
      252,
      177,
      91,
      106,
      203,
      190,
      57,
      74,
      76,
      88,
      207,
      208,
      239,
      170,
      251,
      67,
      77,
      51,
      133,
      69,
      249,
      2,
      127,
      80,
      60,
      159,
      168,
      81,
      163,
      64,
      143,
      146,
      157,
      56,
      245,
      188,
      182,
      218,
      33,
      16,
      255,
      243,
      210,
      205,
      12,
      19,
      236,
      95,
      151,
      68,
      23,
      196,
      167,
      126,
      61,
      100,
      93,
      25,
      115,
      96,
      129,
      79,
      220,
      34,
      42,
      144,
      136,
      70,
      238,
      184,
      20,
      222,
      94,
      11,
      219,
      224,
      50,
      58,
      10,
      73,
      6,
      36,
      92,
      194,
      211,
      172,
      98,
      145,
      149,
      228,
      121,
      231,
      200,
      55,
      109,
      141,
      213,
      78,
      169,
      108,
      86,
      244,
      234,
      101,
      122,
      174,
      8,
      186,
      120,
      37,
      46,
      28,
      166,
      180,
      198,
      232,
      221,
      116,
      31,
      75,
      189,
      139,
      138,
      112,
      62,
      181,
      102,
      72,
      3,
      246,
      14,
      97,
      53,
      87,
      185,
      134,
      193,
      29,
      158,
      225,
      248,
      152,
      17,
      105,
      217,
      142,
      148,
      155,
      30,
      135,
      233,
      206,
      85,
      40,
      223,
      140,
      161,
      137,
      13,
      191,
      230,
      66,
      104,
      65,
      153,
      45,
      15,
      176,
      84,
      187,
      22
   };
   private static final int[] INV_SBOX = new int[256];
   private static final int[] RCON = new int[]{1, 2, 4, 8, 16, 32, 64};
   private static final int[] MUL2 = new int[256];
   private static final int[] MUL3 = new int[256];
   private static final int[] MUL9 = new int[256];
   private static final int[] MUL11 = new int[256];
   private static final int[] MUL13 = new int[256];
   private static final int[] MUL14 = new int[256];
   private final int[] roundKeys;

   public Aes256Ecb(byte[] key) {
      if (key != null && key.length == 32) {
         this.roundKeys = expandKey(key);
      } else {
         throw new IllegalArgumentException("AES-256 requires a 32-byte key");
      }
   }

   private static int gmul(int a, int b) {
      int p = 0;

      for (int i = 0; i < 8; i++) {
         if ((b & 1) != 0) {
            p ^= a;
         }

         boolean hi = (a & 128) != 0;
         a = a << 1 & 0xFF;
         if (hi) {
            a ^= 27;
         }

         b >>>= 1;
      }

      return p;
   }

   private static int[] expandKey(byte[] key) {
      int[] w = new int[60];

      for (int i = 0; i < 8; i++) {
         w[i] = (key[4 * i] & 255) << 24 | (key[4 * i + 1] & 255) << 16 | (key[4 * i + 2] & 255) << 8 | key[4 * i + 3] & 255;
      }

      for (int i = 8; i < w.length; i++) {
         int temp = w[i - 1];
         if (i % 8 == 0) {
            temp = subWord(temp << 8 | temp >>> 24) ^ RCON[i / 8 - 1] << 24;
         } else if (i % 8 == 4) {
            temp = subWord(temp);
         }

         w[i] = w[i - 8] ^ temp;
      }

      return w;
   }

   private static int subWord(int word) {
      return SBOX[word >>> 24 & 0xFF] << 24 | SBOX[word >>> 16 & 0xFF] << 16 | SBOX[word >>> 8 & 0xFF] << 8 | SBOX[word & 0xFF];
   }

   public byte[] encryptPkcs7(byte[] input, int offset, int length) {
      int padLen = 16 - length % 16;
      int total = length + padLen;
      byte[] out = new byte[total];
      byte[] block = new byte[16];
      int fullBlocks = length / 16;

      for (int b = 0; b < fullBlocks; b++) {
         this.encryptBlock(input, offset + b * 16, out, b * 16);
      }

      int rem = length % 16;
      System.arraycopy(input, offset + fullBlocks * 16, block, 0, rem);
      Arrays.fill(block, rem, 16, (byte)padLen);
      this.encryptBlock(block, 0, out, fullBlocks * 16);
      return out;
   }

   public byte[] decryptPkcs7(byte[] input, int offset, int length) {
      if (length > 0 && length % 16 == 0) {
         byte[] out = new byte[length];

         for (int pos = 0; pos < length; pos += 16) {
            this.decryptBlock(input, offset + pos, out, pos);
         }

         int pad = out[length - 1] & 255;
         if (pad >= 1 && pad <= 16) {
            for (int i = length - pad; i < length; i++) {
               int b = out[i] & 255;
               if (b != pad) {
                  throw new IllegalArgumentException(
                     "Corrupted PKCS#7 padding byte at offset "
                        + i
                        + " of "
                        + length
                        + ": expected 0x"
                        + String.format("%02X", pad)
                        + ", found 0x"
                        + String.format("%02X", b)
                  );
               }
            }

            return Arrays.copyOf(out, length - pad);
         } else {
            throw new IllegalArgumentException(
               "Invalid PKCS#7 padding byte at end of ciphertext: 0x"
                  + String.format("%02X", pad)
                  + " ("
                  + pad
                  + "), expected 1..16 (wrong key, non-standard padding, or corrupted final block)"
            );
         }
      } else {
         throw new IllegalArgumentException(
            "Invalid AES ciphertext length: " + length + " bytes (must be a positive multiple of 16; remainder=" + length % 16 + ")"
         );
      }
   }

   public byte[] decryptRawBlocks(byte[] input, int offset, int length) {
      if (input != null && length >= 16) {
         int usable = length / 16 * 16;
         byte[] out = new byte[usable];

         for (int pos = 0; pos < usable; pos += 16) {
            this.decryptBlock(input, offset + pos, out, pos);
         }

         int pad = out[usable - 1] & 255;
         if (pad >= 1 && pad <= 16) {
            boolean validPkcs7 = true;

            for (int i = usable - pad; i < usable; i++) {
               if ((out[i] & 255) != pad) {
                  validPkcs7 = false;
                  break;
               }
            }

            if (validPkcs7) {
               return Arrays.copyOf(out, usable - pad);
            }
         }

         int end;
         for (end = usable; end > 0; end--) {
            int b = out[end - 1] & 255;
            if (b != 0 && (b < 1 || b > 16 || b == 9 || b == 10 || b == 13)) {
               break;
            }
         }

         return Arrays.copyOf(out, end);
      } else {
         return new byte[0];
      }
   }

   private void encryptBlock(byte[] in, int inOff, byte[] out, int outOff) {
      int[] s = new int[16];

      for (int i = 0; i < 16; i++) {
         s[i] = in[inOff + i] & 255;
      }

      this.addRoundKey(s, 0);

      for (int round = 1; round < 14; round++) {
         for (int i = 0; i < 16; i++) {
            s[i] = SBOX[s[i]];
         }

         shiftRows(s);
         mixColumns(s);
         this.addRoundKey(s, round);
      }

      for (int i = 0; i < 16; i++) {
         s[i] = SBOX[s[i]];
      }

      shiftRows(s);
      this.addRoundKey(s, 14);

      for (int i = 0; i < 16; i++) {
         out[outOff + i] = (byte)s[i];
      }
   }

   private void decryptBlock(byte[] in, int inOff, byte[] out, int outOff) {
      int[] s = new int[16];

      for (int i = 0; i < 16; i++) {
         s[i] = in[inOff + i] & 255;
      }

      this.addRoundKey(s, 14);

      for (int round = 13; round >= 1; round--) {
         invShiftRows(s);

         for (int i = 0; i < 16; i++) {
            s[i] = INV_SBOX[s[i]];
         }

         this.addRoundKey(s, round);
         invMixColumns(s);
      }

      invShiftRows(s);

      for (int i = 0; i < 16; i++) {
         s[i] = INV_SBOX[s[i]];
      }

      this.addRoundKey(s, 0);

      for (int i = 0; i < 16; i++) {
         out[outOff + i] = (byte)s[i];
      }
   }

   private void addRoundKey(int[] s, int round) {
      int base = round * 4;

      for (int col = 0; col < 4; col++) {
         int rk = this.roundKeys[base + col];
         int idx = col * 4;
         s[idx] ^= rk >>> 24 & 0xFF;
         s[idx + 1] = s[idx + 1] ^ rk >>> 16 & 0xFF;
         s[idx + 2] = s[idx + 2] ^ rk >>> 8 & 0xFF;
         s[idx + 3] = s[idx + 3] ^ rk & 0xFF;
      }
   }

   private static void shiftRows(int[] s) {
      int t = s[1];
      s[1] = s[5];
      s[5] = s[9];
      s[9] = s[13];
      s[13] = t;
      t = s[2];
      s[2] = s[10];
      s[10] = t;
      t = s[6];
      s[6] = s[14];
      s[14] = t;
      t = s[15];
      s[15] = s[11];
      s[11] = s[7];
      s[7] = s[3];
      s[3] = t;
   }

   private static void invShiftRows(int[] s) {
      int t = s[13];
      s[13] = s[9];
      s[9] = s[5];
      s[5] = s[1];
      s[1] = t;
      t = s[2];
      s[2] = s[10];
      s[10] = t;
      t = s[6];
      s[6] = s[14];
      s[14] = t;
      t = s[3];
      s[3] = s[7];
      s[7] = s[11];
      s[11] = s[15];
      s[15] = t;
   }

   private static void mixColumns(int[] s) {
      for (int col = 0; col < 4; col++) {
         int i = col * 4;
         int a0 = s[i];
         int a1 = s[i + 1];
         int a2 = s[i + 2];
         int a3 = s[i + 3];
         s[i] = MUL2[a0] ^ MUL3[a1] ^ a2 ^ a3;
         s[i + 1] = a0 ^ MUL2[a1] ^ MUL3[a2] ^ a3;
         s[i + 2] = a0 ^ a1 ^ MUL2[a2] ^ MUL3[a3];
         s[i + 3] = MUL3[a0] ^ a1 ^ a2 ^ MUL2[a3];
      }
   }

   private static void invMixColumns(int[] s) {
      for (int col = 0; col < 4; col++) {
         int i = col * 4;
         int a0 = s[i];
         int a1 = s[i + 1];
         int a2 = s[i + 2];
         int a3 = s[i + 3];
         s[i] = MUL14[a0] ^ MUL11[a1] ^ MUL13[a2] ^ MUL9[a3];
         s[i + 1] = MUL9[a0] ^ MUL14[a1] ^ MUL11[a2] ^ MUL13[a3];
         s[i + 2] = MUL13[a0] ^ MUL9[a1] ^ MUL14[a2] ^ MUL11[a3];
         s[i + 3] = MUL11[a0] ^ MUL13[a1] ^ MUL9[a2] ^ MUL14[a3];
      }
   }

   static {
      for (int i = 0; i < 256; i++) {
         INV_SBOX[SBOX[i]] = i;
         MUL2[i] = gmul(i, 2);
         MUL3[i] = gmul(i, 3);
         MUL9[i] = gmul(i, 9);
         MUL11[i] = gmul(i, 11);
         MUL13[i] = gmul(i, 13);
         MUL14[i] = gmul(i, 14);
      }
   }
}
