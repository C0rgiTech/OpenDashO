package com.preemptive.dasho;

import com.preemptive.dasho.BinarySignatureMatcher;
import com.preemptive.dasho.ByteStreams;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexHeader;
import com.preemptive.dasho.DexVersionResolver;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.X509CertificateBinder;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

public class DexHeaderParser {
   public static int parseHeader(@NonNull InputStream param0) throws IOException {
      if (!param0.markSupported()) {
         throw new IllegalArgumentException("InputStream must support mark");
      } else {
         param0.mark(44);
         var v1 = new byte[44];

         try {
            ByteStreams.readFully(param0, v1);
         } catch (EOFException var5) {
            throw new DexFileReader.DexParseException("File is too short");
         } finally {
            param0.reset();
         }

         return checkMagic(v1, 0);
      }
   }

    public static int checkMagic(@NonNull byte[] param0, int param1) {
        int v2 = DexVersionResolver.readVersion(param0, param1);
        if (v2 == -1) {
            StringBuilder v3 = new StringBuilder("Not a valid dex magic value:");
            int v4 = 0;
            while (true) {
                if (v4 >= 8) {
                    throw new DexFileReader.DexParseException(v3.toString());
                }
                v3.append(String.format(" %02x", param0[v4]));
                ++v4;
            }
        }
        if (!DexVersionResolver.isValidVersion(v2)) {
            throw new InvalidDexException(String.format("Dex version %03d is not supported", v2));
        }
        int v3 = DexVersionResolver.findVersion(param0, param1);
        if (v3 == 2018915346) {
            throw new InvalidDexException("Big endian dex files are not supported");
        }
        if (v3 == 305419896) {
            return v2;
        }
        throw new UnsupportedDexException(String.format("Invalid endian tag: 0x%x", v3));
    }

    public static int checkEndian(@NonNull byte[] param0, int param1) {
        int v2 = DexHeader.getDexVersion(param0, param1);
        if (v2 != -1) {
            if (!DexHeader.isSupportedVersion(v2)) {
                throw new InvalidDexException(String.format("Dex version %03d is not supported", v2));
            }
            int v3 = DexVersionResolver.findVersion(param0, param1);
            if (v3 == 2018915346) {
                throw new InvalidDexException("Big endian dex files are not supported");
            }
            if (v3 != 305419896) {
                throw new UnsupportedDexException(String.format("Invalid endian tag: 0x%x", v3));
            }
            return v2;
        }
        StringBuilder v3 = new StringBuilder("Not a valid cdex magic value:");
        int v4 = 0;
        while (true) {
            if (v4 >= 8) {
                throw new DexFileReader.DexParseException(v3.toString());
            }
            v3.append(String.format(" %02x", param0[param1 + v4]));
            ++v4;
        }
    }

    public static void readHeader(@NonNull InputStream param0) throws IOException {
        if (!param0.markSupported()) {
            throw new IllegalArgumentException("InputStream must support mark");
        }
        param0.mark(8);
        byte[] v1 = new byte[8];
        try {
            ByteStreams.readFully(param0, v1);
        }
        catch (EOFException eOFException) {
            throw new X509CertificateBinder.CertificateParseException("File is too short");
        }
        finally {
            param0.reset();
        }
        DexHeaderParser.parseOdexHeader(v1, 0);
    }

    public static void parseOdexHeader(@NonNull byte[] param0, int param1) {
        int v2 = BinarySignatureMatcher.indexOf(param0, param1);
        if (v2 != -1) {
            if (!BinarySignatureMatcher.isMarkerByte(v2)) {
                throw new InvalidDexException(String.format("Odex version %03d is not supported", v2));
            }
            return;
        }
        StringBuilder v3 = new StringBuilder("Not a valid odex magic value:");
        int v4 = 0;
        while (true) {
            if (v4 >= 8) {
                throw new X509CertificateBinder.CertificateParseException(v3.toString());
            }
            v3.append(String.format(" %02x", param0[v4]));
            ++v4;
        }
    }

    public static class InvalidDexException
    extends RuntimeException {
        public InvalidDexException() {
        }

        public InvalidDexException(String param1) {
            super(param1);
        }
    }

    public static class UnsupportedDexException
    extends RuntimeException {
        public UnsupportedDexException() {
        }

        public UnsupportedDexException(String param1) {
            super(param1);
        }
    }
}

