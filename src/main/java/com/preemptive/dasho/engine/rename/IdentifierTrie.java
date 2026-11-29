package com.preemptive.dasho.engine.rename;

import com.preemptive.exception.InvalidAlphabetException;
import java.util.Map;
import java.util.TreeSet;
import java.util.WeakHashMap;

public class IdentifierTrie {
    private static final Map<String, IdentifierTrie> children = new WeakHashMap<String, IdentifierTrie>();
    public static final IdentifierTrie parent = new IdentifierTrie("abcdefghijklmnopqrstuvwxyz_0123456789");
    private final char[] characters;
    private final int depth;
    private final int[] firstChildIndexes;
    private final int[] siblingIndexes;
    private final int[] characterIndexes;

    public static synchronized IdentifierTrie childFor(String param0) throws InvalidAlphabetException {
        if (param0 == null || param0.trim().length() == 0) {
            return parent;
        }
        IdentifierTrie v1 = children.get(param0);
        if (v1 == null) {
            v1 = new IdentifierTrie(param0);
            children.put(param0, v1);
        }
        return v1;
    }

   private IdentifierTrie(String param1) throws InvalidAlphabetException {
      insert(param1);
      this.characters = param1.trim().toCharArray();
      this.depth = this.characters.length;
      int v2 = 0;

      while (v2 < this.depth && Character.isJavaIdentifierStart(this.characters[v2])) {
         v2++;
      }

      int v3 = 1;

      for (long v4 = 1L; v4 * v2 < 2147483647L && v3 < 256; v3++) {
         v4 = v4 * this.depth + 1L;
      }

      this.siblingIndexes = new int[v3];
      this.firstChildIndexes = new int[v3];
      this.siblingIndexes[1] = this.firstChildIndexes[1] = v2;
      this.characterIndexes = new int[v3];
      this.characterIndexes[0] = 1;
      this.characterIndexes[1] = this.depth;

      for (int v6 = 2; v6 < this.siblingIndexes.length; v6++) {
         this.firstChildIndexes[v6] = this.firstChildIndexes[v6 - 1] * this.depth;
         this.siblingIndexes[v6] = this.firstChildIndexes[v6] + this.siblingIndexes[v6 - 1];
         this.characterIndexes[v6] = this.characterIndexes[v6 - 1] * this.depth;
      }
   }

    public char characterAt(int param1) {
        return this.characters[param1];
    }

    public int childIndexAt(int param1) {
        return this.characterIndexes[param1];
    }

    public int firstChildAt(int param1) {
        return this.siblingIndexes[param1];
    }

    public int nextSiblingAt(int param1) {
        return this.firstChildIndexes[param1];
    }

    public int getDepth() {
        return this.firstChildIndexes.length;
    }

    public String toString() {
        return new String(this.characters);
    }

    public static void insert(String param0) throws InvalidAlphabetException {
        Character v6 = null;
        int v4;
        TreeSet<Character> v3;
        int v2;
        char[] v1;
        block8: {
            Character v5 = null;
            if (param0 == null) {
                throw new InvalidAlphabetException(null, 0, "null characters");
            }
            v1 = param0.trim().toCharArray();
            v2 = v1.length;
            if (v2 <= 1) {
                throw new InvalidAlphabetException(param0, v2, "Too short");
            }
            v3 = new TreeSet<Character>();
            v4 = 0;
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    v3.add(v5);
                    ++v4;
                }
                if (v4 < v2 && Character.isJavaIdentifierStart((v5 = Character.valueOf(v1[v4])).charValue())) continue;
                if (v4 == 0) {
                    throw new InvalidAlphabetException(param0, v4, "No valid starting characters");
                }
                break block8;
            } while (!v3.contains(v5));
            throw new InvalidAlphabetException(param0, v4, "Duplicate character");
        }
        int v5 = v4;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                v3.add(v6);
                ++v5;
            }
            if (v5 >= v2) {
                return;
            }
            v6 = Character.valueOf(v1[v5]);
            if (Character.isJavaIdentifierPart(v6.charValue())) continue;
            throw new InvalidAlphabetException(param0, v5, "Not a valid identifier character");
        } while (!v3.contains(v6));
        throw new InvalidAlphabetException(param0, v5, "Duplicate character");
    }
}
