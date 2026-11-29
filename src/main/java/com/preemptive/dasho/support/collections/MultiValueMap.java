package com.preemptive.dasho.support.collections;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MultiValueMap<V>
extends LinkedHashMap<String, List<V>> {
    public MultiValueMap() {
    }

    public MultiValueMap(Map<String, List<V>> param1) {
        super(param1);
    }

    public MultiValueMap(MultiValueMap<V> param1) {
        super(param1);
    }

    public List<V> getList(String param1) {
        List v2 = (List)super.get(param1);
        if (v2 == null || v2.isEmpty()) {
            return null;
        }
        return v2;
    }

    public V get(String param1, int param2) {
        List<V> v3 = this.getList(param1);
        if (v3 == null) {
            return null;
        }
        if (param2 != 0 || !v3.isEmpty()) {
            return v3.get(param2);
        }
        return null;
    }

    public String getJoined(String param1) {
        List v2 = (List)this.get(param1);
        if (v2 == null) return null;
        if (v2.isEmpty()) {
            return null;
        }
        if (v2.size() == 1) {
            return v2.get(0).toString();
        }
        StringBuilder v3 = new StringBuilder(128);
        Iterator v4 = v2.iterator();
        while (v4.hasNext()) {
            var v5 = v4.next();
            if (v5 == null) continue;
            if (v3.length() > 0) {
                v3.append(',');
            }
            v3.append(v5.toString());
        }
        return v3.toString();
    }

    public List<V> putSingle(String param1, V param2) {
        if (param2 == null) {
            return super.put(param1, null);
        }
        ArrayList<V> v3 = new ArrayList<V>();
        v3.add(param2);
        return this.put(param1, v3);
    }

    public void add(String param1, V param2) {
        ArrayList<V> v3 = (ArrayList<V>)this.get(param1);
        if (v3 == null) {
            v3 = new ArrayList<V>();
        }
        v3.add(param2);
        super.put(param1, v3);
    }

    public void addAll(String param1, List<V> param2) {
        ArrayList<V> v3 = (ArrayList<V>)this.get(param1);
        if (v3 == null) {
            v3 = new ArrayList<V>();
        }
        v3.addAll(param2);
        this.put(param1, v3);
    }

    public boolean merge(MultiValueMap<V> param1) {
        boolean v2 = false;
        if (param1 == null) return false;
        if (param1.isEmpty()) {
            return false;
        }
        Iterator<Map.Entry<String, List<V>>> v3 = param1.entrySet().iterator();
        while (v3.hasNext()) {
            Map.Entry v4 = v3.next();
            String v5 = (String)v4.getKey();
            List v6 = (List)v4.getValue();
            if (this.containsKey(v5)) {
                v2 = true;
            }
            this.addAll(v5, v6);
        }
        return v2;
    }

    @Override
    public String toString() {
        Iterator<Map.Entry<String, List<V>>> v1 = this.entrySet().iterator();
        StringBuilder v2 = new StringBuilder();
        v2.append('{');
        boolean v3 = false;
        while (true) {
            if (!v1.hasNext()) {
                v2.append('}');
                return v2.toString();
            }
            Map.Entry v4 = v1.next();
            if (v3) {
                v2.append(", ");
            }
            String v5 = (String)v4.getKey();
            List v6 = (List)v4.getValue();
            v2.append(v5);
            v2.append('=');
            if (v6.size() == 1) {
                v2.append(v6.get(0));
            } else {
                v2.append(v6);
            }
            v3 = true;
        }
    }

    public Map<String, String[]> toArrayMap() {
        LinkedHashMap<String, String[]> v1 = new LinkedHashMap<String, String[]>(this.size() * 3 / 2){

            @Override
            public String toString() {
                StringBuilder v1 = new StringBuilder();
                v1.append('{');
                Iterator v2 = super.keySet().iterator();
                while (true) {
                    String v3;
                    if (v2.hasNext()) {
                        v3 = (String)v2.next();
                        if (v1.length() > 1) {
                            v1.append(',');
                        }
                    } else {
                        v1.append('}');
                        return v1.toString();
                    }
                    v1.append(v3);
                    v1.append('=');
                    v1.append(Arrays.asList((String[])super.get(v3)));
                }
            }
        };
        for (Map.Entry v3 : this.entrySet()) {
            String[] v4 = null;
            if (v3.getValue() != null) {
                v4 = new String[((List)v3.getValue()).size()];
                v4 = (String[])((List)v3.getValue()).toArray(v4);
            }
            v1.put((String)v3.getKey(), v4);
        }
        return v1;
    }
}
