package com.preemptive.dasho.support.crypto;

import java.net.Socket;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.X509ExtendedKeyManager;

public class X509KeyManagerWrapper
extends X509ExtendedKeyManager {
    private final String keyAlias;
    private final X509ExtendedKeyManager keyManager;

    public X509KeyManagerWrapper(X509ExtendedKeyManager param1, String param2) {
        this.keyAlias = param2;
        this.keyManager = param1;
    }

    @Override
   public String chooseClientAlias(String[] param1, Principal[] param2, Socket param3) {
      if (this.keyAlias == null) {
         return this.keyManager.chooseClientAlias(param1, param2, param3);
      } else {
         for (String v6 : param1) {
            String[] v7 = (String[])this.keyManager.getClientAliases(v6, param2);
            if (v7 != null) {
               for (Object v10 : v7) {
                  if (this.keyAlias.equals(v10)) {
                     return this.keyAlias;
                  }
               }
            }
         }

         return null;
      }
   }

    @Override
    public String chooseServerAlias(String param1, Principal[] param2, Socket param3) {
        block4: {
            if (this.keyAlias == null) {
                return this.keyManager.chooseServerAlias(param1, param2, param3);
            }
            String[] v4 = this.keyManager.getServerAliases(param1, param2);
            if (v4 != null) {
                String v7;
                int v5 = v4.length;
                int v6 = 0;
                boolean bl = true;
                do {
                    if (!bl || (bl = false) || !true) {
                        ++v6;
                    }
                    if (v6 >= v5) break block4;
                } while (!this.keyAlias.equals(v7 = v4[v6]));
                return this.keyAlias;
            }
        }
        return null;
    }

    @Override
    public String[] getClientAliases(String param1, Principal[] param2) {
        return this.keyManager.getClientAliases(param1, param2);
    }

    @Override
    public String[] getServerAliases(String param1, Principal[] param2) {
        return this.keyManager.getServerAliases(param1, param2);
    }

    @Override
    public X509Certificate[] getCertificateChain(String param1) {
        return this.keyManager.getCertificateChain(param1);
    }

    @Override
    public PrivateKey getPrivateKey(String param1) {
        return this.keyManager.getPrivateKey(param1);
    }

    @Override
    public String chooseEngineServerAlias(String param1, Principal[] param2, SSLEngine param3) {
        if (this.keyAlias == null) {
            return this.keyManager.chooseEngineServerAlias(param1, param2, param3);
        }
        String[] v4 = this.keyManager.getServerAliases(param1, param2);
        if (v4 == null) {
            return null;
        }
        for (int v6 = 0; v6 < v4.length; ++v6) {
            if (this.keyAlias.equals(v4[v6])) {
                return this.keyAlias;
            }
        }
        return null;
    }

    @Override
   public String chooseEngineClientAlias(String[] param1, Principal[] param2, SSLEngine param3) {
      if (this.keyAlias == null) {
         return this.keyManager.chooseEngineClientAlias(param1, param2, param3);
      } else {
         for (String v6 : param1) {
            String[] v7 = (String[])this.keyManager.getClientAliases(v6, param2);
            if (v7 != null) {
               for (Object v10 : v7) {
                  if (this.keyAlias.equals(v10)) {
                     return this.keyAlias;
                  }
               }
            }
         }

         return null;
      }
   }
}
