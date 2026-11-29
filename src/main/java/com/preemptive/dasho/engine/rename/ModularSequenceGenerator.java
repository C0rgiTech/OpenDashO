package com.preemptive.dasho.engine.rename;

import java.util.Arrays;
import java.util.Random;

public class ModularSequenceGenerator {
    private static final int[] PRIMES = new int[]{107, 167, 227, 263, 347, 383, 467, 563, 719, 839, 983, 1187, 1307, 1439, 1619, 1823, 2027, 2447, 2819, 3119, 3467, 3863, 4259, 4703, 5387, 5927, 6599, 7523, 8423, 9467, 10463, 11699, 12899, 14207, 15647, 17327, 19079, 21059, 23399, 25799, 28499, 31547, 34703, 38327, 42179, 46559, 51287, 56807, 62507, 68879, 75983, 83939, 92363, 101747, 112019, 123407, 135887, 149519, 164987, 181499, 199679, 219683, 241667, 266027, 293087, 322403, 354647, 390263, 429347, 472523, 520019, 572087, 629807, 693179, 762647, 838919, 923123, 1015559, 1117199, 1229279, 1352207, 1487867, 1636787, 1801187, 1981523, 2180027, 2398247, 2638667, 2902787, 3193283, 3512819, 3864683, 4251323, 4676807, 5144759, 5659307, 6225719, 6848483, 7534883, 8288543, 9117443, 10029959, 11033279, 12137003, 13351343, 14686643, 16156523, 17772179, 19549787, 21505007, 23655683, 26021819, 28624139, 31486739, 34635827, 38099519, 41910059, 46101827, 50712059, 0x3533537, 61364399, 67500887, 74251523, 81677159, 89845079, 98830223, 108713447, 119585003, 131543747, 144698123, 159168287, 175085507, 192594107, 211853963, 233039363, 256343447, 281977859, 310175819, 341193407, 375313439, 412846199, 454130927, 499544063, 549499079, 604449359, 664895027, 731385647, 804524723, 884977319, 973475843, 1070824127, 1177906883, 1295699267, 1425269603, 1567796687, 1724576759, 1897034639, 2086738427, 0x7FFFFFBB};
    private final int modulus;
    private final int multiplier;
    private int current;
    private int generatedCount;

    public ModularSequenceGenerator(int param1, Random param2) {
        this.modulus = ModularSequenceGenerator.nextPrime(param1);
        this.multiplier = ModularSequenceGenerator.findPrimitiveRoot(this.modulus, param2);
        this.current = param2.nextInt(this.modulus - 1) + 1;
        this.generatedCount = 1;
    }

    public boolean hasNext() {
        return this.generatedCount <= this.modulus - 1;
    }

    public int next() {
        this.current = ModularSequenceGenerator.multiplyMod(this.current, this.multiplier, this.modulus);
        ++this.generatedCount;
        return this.current;
    }

    public static int multiplyMod(int param0, int param1, int param2) {
        return (int)((long)param0 * (long)param1 % (long)param2);
    }

   public static int modPow(int param0, int param1, int param2) {
      if (param0 >= 0 && param1 >= 0 && param2 > 0) {
         int v3 = 1;

         for (int v4 = param0; param1 > 0; v4 = multiplyMod(v4, v4, param2)) {
            if (param1 % 2 == 1) {
               v3 = multiplyMod(v3, v4, param2);
            }

            param1 /= 2;
         }

         return v3;
      } else {
         throw new ArithmeticException("modularExponentiation requires value and power to be non-negative and modulus to be strictly positive");
      }
   }

    public static int findPrimitiveRoot(int param0, Random param1) {
        int v4;
        int v2 = (param0 - 1) / 2;
        int v3 = 1;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 <= 100) continue;
            throw new RuntimeException("Unable to find primitive element for random renaming for " + param0 + " after " + 100 + " attempts. Please contact support.");
        } while (ModularSequenceGenerator.modPow(v4 = param1.nextInt(param0 - 3) + 2, v2, param0) == 1);
        return v4;
    }

    public static int nextPrime(int param0) {
        int v1 = Arrays.binarySearch(PRIMES, param0);
        if (v1 < 0) {
            v1 = -(v1 + 1);
        }
        if (v1 >= PRIMES.length) {
            v1 = PRIMES.length - 1;
        }
        return PRIMES[v1];
    }
}
