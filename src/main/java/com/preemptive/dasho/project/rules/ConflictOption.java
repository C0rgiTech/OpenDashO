package com.preemptive.dasho.project.rules;

public enum ConflictOption {
    REPLACE_OPTION,
    CANCEL_OPTION,
    NO_CONFLICT_OPTION,
    CLOSED_OPTION;


    public static ConflictOption fromDialogResult(int param0) {
        switch (param0) {
            case -1: {
                return CLOSED_OPTION;
            }
            case 0: {
                return REPLACE_OPTION;
            }
            case 1: {
                return CANCEL_OPTION;
            }
        }
        return NO_CONFLICT_OPTION;
    }
}
