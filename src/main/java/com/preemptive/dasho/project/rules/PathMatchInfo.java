package com.preemptive.dasho.project.rules;

public interface PathMatchInfo {
    public static final PathMatchInfo EMPTY = new PathMatchInfo(){

        @Override
        public String getPathMatch() {
            return null;
        }

        @Override
        public String getPathInfo() {
            return null;
        }

        public String toString() {
            return PathMatchInfo.class.getSimpleName() + ".EMPTY";
        }
    };

    public static PathMatchInfo createFrom(final String param0, final String param1) {
        return new PathMatchInfo(){

            @Override
            public String getPathMatch() {
                return param0;
            }

            @Override
            public String getPathInfo() {
                return param1;
            }

            public String toString() {
                return PathMatchInfo.class.getSimpleName() + "[pathMatch=" + param0 + ", pathInfo=" + param1 + "]";
            }
        };
    }

    public String getPathMatch();

    public String getPathInfo();
}
