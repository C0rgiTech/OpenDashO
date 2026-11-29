package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.bytecode.model.AsmType;

public final class OpcodeDescriptor {
    private static final OpcodeDescriptor[] wide = new OpcodeDescriptor[256];
    public final int operandKind;
    public final String characteristic;
    public final int operandCount;
    public final boolean description;
    private final int opcode;
    private final AsmType name;

    private OpcodeDescriptor(int param1, String param2, int param3, int param4, AsmType param5) {
        this(param1, param2, param3, param4, param5, false);
    }

    private OpcodeDescriptor(int param1, String param2, int param3, int param4, AsmType param5, boolean param6) {
        if (wide[param1] != null) {
            throw new IllegalArgumentException(Integer.toString(param1));
        }
        this.operandKind = param1;
        this.characteristic = param2;
        this.operandCount = param3;
        this.opcode = param4;
        this.name = param5;
        this.description = param6;
        OpcodeDescriptor.wide[param1] = this;
    }

    public int getOpcode() {
        return this.opcode;
    }

    public AsmType getOperandType() {
        return this.name;
    }

    public final boolean isWide() {
        return this.operandKind == 191 || this.operandKind >= 172 && this.operandKind <= 177;
    }

    public static OpcodeDescriptor forOpcode(int param0) {
        return wide[param0];
    }

    public String toString() {
        return this.characteristic;
    }

    static {
        new OpcodeDescriptor(0, "nop", 1, 0, AsmType.VOID_TYPE);
        new OpcodeDescriptor(1, "aconst_null", 1, 0, AsmType.METHOD_TYPE);
        new OpcodeDescriptor(2, "iconst_m1", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(3, "iconst_0", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(4, "iconst_1", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(5, "iconst_2", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(6, "iconst_3", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(7, "iconst_4", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(8, "iconst_5", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(9, "lconst_0", 1, 0, AsmType.LONG_TYPE);
        new OpcodeDescriptor(10, "lconst_1", 1, 0, AsmType.LONG_TYPE);
        new OpcodeDescriptor(11, "fconst_0", 1, 0, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(12, "fconst_1", 1, 0, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(13, "fconst_2", 1, 0, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(14, "dconst_0", 1, 0, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(15, "dconst_1", 1, 0, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(16, "bipush", 2, 0, AsmType.BYTE_TYPE);
        new OpcodeDescriptor(17, "sipush", 3, 0, AsmType.SHORT_TYPE);
        new OpcodeDescriptor(18, "ldc", 2, 0, null);
        new OpcodeDescriptor(19, "ldc_w", 3, 0, null);
        new OpcodeDescriptor(20, "ldc2_w", 3, 0, null);
        new OpcodeDescriptor(21, "iload", 2, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(22, "lload", 2, 0, AsmType.LONG_TYPE);
        new OpcodeDescriptor(23, "fload", 2, 0, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(24, "dload", 2, 0, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(25, "aload", 2, 0, AsmType.OBJECT_KIND);
        new OpcodeDescriptor(26, "iload_0", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(27, "iload_1", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(28, "iload_2", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(29, "iload_3", 1, 0, AsmType.INT_TYPE);
        new OpcodeDescriptor(30, "lload_0", 1, 0, AsmType.LONG_TYPE);
        new OpcodeDescriptor(31, "lload_1", 1, 0, AsmType.LONG_TYPE);
        new OpcodeDescriptor(32, "lload_2", 1, 0, AsmType.LONG_TYPE);
        new OpcodeDescriptor(33, "lload_3", 1, 0, AsmType.LONG_TYPE);
        new OpcodeDescriptor(34, "fload_0", 1, 0, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(35, "fload_1", 1, 0, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(36, "fload_2", 1, 0, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(37, "fload_3", 1, 0, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(38, "dload_0", 1, 0, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(39, "dload_1", 1, 0, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(40, "dload_2", 1, 0, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(41, "dload_3", 1, 0, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(42, "aload_0", 1, 0, AsmType.OBJECT_KIND);
        new OpcodeDescriptor(43, "aload_1", 1, 0, AsmType.OBJECT_KIND);
        new OpcodeDescriptor(44, "aload_2", 1, 0, AsmType.OBJECT_KIND);
        new OpcodeDescriptor(45, "aload_3", 1, 0, AsmType.OBJECT_KIND);
        new OpcodeDescriptor(46, "iaload", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(47, "laload", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(48, "faload", 1, 2, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(49, "daload", 1, 2, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(50, "aaload", 1, 2, AsmType.OBJECT_KIND);
        new OpcodeDescriptor(51, "baload", 1, 2, AsmType.BYTE_TYPE);
        new OpcodeDescriptor(52, "caload", 1, 2, AsmType.CHAR_TYPE);
        new OpcodeDescriptor(53, "saload", 1, 2, AsmType.SHORT_TYPE);
        new OpcodeDescriptor(54, "istore", 2, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(55, "lstore", 2, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(56, "fstore", 2, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(57, "dstore", 2, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(58, "astore", 2, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(59, "istore_0", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(60, "istore_1", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(61, "istore_2", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(62, "istore_3", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(63, "lstore_0", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(64, "lstore_1", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(65, "lstore_2", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(66, "lstore_3", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(67, "fstore_0", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(68, "fstore_1", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(69, "fstore_2", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(70, "fstore_3", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(71, "dstore_0", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(72, "dstore_1", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(73, "dstore_2", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(74, "dstore_3", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(75, "astore_0", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(76, "astore_1", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(77, "astore_2", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(78, "astore_3", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(79, "iastore", 1, 3, AsmType.VOID_TYPE);
        new OpcodeDescriptor(80, "lastore", 1, 3, AsmType.VOID_TYPE);
        new OpcodeDescriptor(81, "fastore", 1, 3, AsmType.VOID_TYPE);
        new OpcodeDescriptor(82, "dastore", 1, 3, AsmType.VOID_TYPE);
        new OpcodeDescriptor(83, "aastore", 1, 3, AsmType.VOID_TYPE);
        new OpcodeDescriptor(84, "bastore", 1, 3, AsmType.VOID_TYPE);
        new OpcodeDescriptor(85, "castore", 1, 3, AsmType.VOID_TYPE);
        new OpcodeDescriptor(86, "sastore", 1, 3, AsmType.VOID_TYPE);
        new OpcodeDescriptor(87, "pop", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(88, "pop2", 1, -1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(89, "dup", 1, 0, null);
        new OpcodeDescriptor(90, "dup_x1", 1, 0, null);
        new OpcodeDescriptor(91, "dup_x2", 1, 0, null);
        new OpcodeDescriptor(92, "dup2", 1, 0, null);
        new OpcodeDescriptor(93, "dup2_x1", 1, 0, null);
        new OpcodeDescriptor(94, "dup2_x2", 1, 0, null);
        new OpcodeDescriptor(95, "swap", 1, 0, null);
        new OpcodeDescriptor(96, "iadd", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(97, "ladd", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(98, "fadd", 1, 2, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(99, "dadd", 1, 2, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(100, "isub", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(101, "lsub", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(102, "fsub", 1, 2, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(103, "dsub", 1, 2, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(104, "imul", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(105, "lmul", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(106, "fmul", 1, 2, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(107, "dmul", 1, 2, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(108, "idiv", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(109, "ldiv", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(110, "fdiv", 1, 2, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(111, "ddiv", 1, 2, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(112, "irem", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(113, "lrem", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(114, "frem", 1, 2, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(115, "drem", 1, 2, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(116, "ineg", 1, 1, AsmType.INT_TYPE);
        new OpcodeDescriptor(117, "lneg", 1, 1, AsmType.LONG_TYPE);
        new OpcodeDescriptor(118, "fneg", 1, 1, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(119, "dneg", 1, 1, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(120, "ishl", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(121, "lshl", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(122, "ishr", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(123, "lshr", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(124, "iushr", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(125, "lushr", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(126, "iand", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(127, "land", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(128, "ior", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(129, "lor", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(130, "ixor", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(131, "lxor", 1, 2, AsmType.LONG_TYPE);
        new OpcodeDescriptor(132, "iinc", 3, 0, AsmType.VOID_TYPE);
        new OpcodeDescriptor(133, "i2l", 1, 1, AsmType.LONG_TYPE);
        new OpcodeDescriptor(134, "i2f", 1, 1, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(135, "i2d", 1, 1, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(136, "l2i", 1, 1, AsmType.INT_TYPE);
        new OpcodeDescriptor(137, "l2f", 1, 1, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(138, "l2d", 1, 1, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(139, "f2i", 1, 1, AsmType.INT_TYPE);
        new OpcodeDescriptor(140, "f2l", 1, 1, AsmType.LONG_TYPE);
        new OpcodeDescriptor(141, "f2d", 1, 1, AsmType.DOUBLE_TYPE);
        new OpcodeDescriptor(142, "d2i", 1, 1, AsmType.INT_TYPE);
        new OpcodeDescriptor(143, "d2l", 1, 1, AsmType.LONG_TYPE);
        new OpcodeDescriptor(144, "d2f", 1, 1, AsmType.FLOAT_TYPE);
        new OpcodeDescriptor(145, "i2b", 1, 1, AsmType.BYTE_TYPE);
        new OpcodeDescriptor(146, "i2c", 1, 1, AsmType.CHAR_TYPE);
        new OpcodeDescriptor(147, "i2s", 1, 1, AsmType.SHORT_TYPE);
        new OpcodeDescriptor(148, "lcmp", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(149, "fcmpl", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(150, "fcmpg", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(151, "dcmpl", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(152, "dcmpg", 1, 2, AsmType.INT_TYPE);
        new OpcodeDescriptor(153, "ifeq", 3, 1, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(154, "ifne", 3, 1, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(155, "iflt", 3, 1, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(156, "ifge", 3, 1, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(157, "ifgt", 3, 1, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(158, "ifle", 3, 1, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(159, "if_icmpeq", 3, 2, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(160, "if_icmpne", 3, 2, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(161, "if_icmplt", 3, 2, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(162, "if_icmpge", 3, 2, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(163, "if_icmpgt", 3, 2, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(164, "if_icmple", 3, 2, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(165, "if_acmpeq", 3, 2, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(166, "if_acmpne", 3, 2, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(167, "goto", 3, 0, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(168, "jsr", 3, 0, AsmType.OBJECT_TYPE, true);
        new OpcodeDescriptor(169, "ret", 2, 0, AsmType.VOID_TYPE);
        new OpcodeDescriptor(170, "tableswitch", 0, 1, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(171, "lookupswitch", 0, 1, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(172, "ireturn", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(173, "lreturn", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(174, "freturn", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(175, "dreturn", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(176, "areturn", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(177, "return", 1, 0, AsmType.VOID_TYPE);
        new OpcodeDescriptor(178, "getstatic", 3, 0, null);
        new OpcodeDescriptor(179, "putstatic", 3, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(180, "getfield", 3, 0, null);
        new OpcodeDescriptor(181, "putfield", 3, 2, AsmType.VOID_TYPE);
        new OpcodeDescriptor(182, "invokevirtual", 3, -1, null);
        new OpcodeDescriptor(183, "invokespecial", 3, -1, null);
        new OpcodeDescriptor(184, "invokestatic", 3, -1, null);
        new OpcodeDescriptor(185, "invokeinterface", 5, -1, null);
        new OpcodeDescriptor(186, "invokedynamic", 5, -1, null);
        new OpcodeDescriptor(187, "new", 3, 0, AsmType.METHOD_KIND);
        new OpcodeDescriptor(188, "newarray", 2, 1, null);
        new OpcodeDescriptor(189, "anewarray", 3, 1, AsmType.invalidSize);
        new OpcodeDescriptor(190, "arraylength", 1, 1, AsmType.INT_TYPE);
        new OpcodeDescriptor(191, "athrow", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(192, "checkcast", 3, 1, null);
        new OpcodeDescriptor(193, "instanceof", 3, 1, AsmType.INT_TYPE);
        new OpcodeDescriptor(194, "monitorenter", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(195, "monitorexit", 1, 1, AsmType.VOID_TYPE);
        new OpcodeDescriptor(196, "wide", 0, 0, AsmType.VOID_TYPE);
        new OpcodeDescriptor(197, "multianewarray", 4, -1, null);
        new OpcodeDescriptor(198, "ifnull", 3, 1, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(199, "ifnonnull", 3, 1, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(200, "goto_w", 5, 0, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(201, "jsr_w", 5, 0, AsmType.OBJECT_TYPE, true);
        new OpcodeDescriptor(202, "breakpoint", 1, 0, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(210, "ret_w", 3, 0, AsmType.VOID_TYPE, true);
        new OpcodeDescriptor(254, "impdep1", 1, 0, AsmType.VOID_TYPE);
        new OpcodeDescriptor(255, "impdep2", 1, 0, AsmType.VOID_TYPE);
    }
}
