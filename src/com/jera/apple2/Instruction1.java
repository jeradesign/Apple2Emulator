package	com.jera.apple2;

public class Instruction1
{
	public Instruction(RAM theRAM, Reg16 addr) throws BadAddressException, UnusedAddressException
	{
		this.decode(theRAM, addr);
	}
	
	public Instruction()
	{
		this.opCode = 0;
		this.operation = 0;
		this.operand = 0;
		this.opMode = 0;
	}
	
	public void decode(RAM theRAM, Reg16 addr) throws BadAddressException, UnusedAddressException
	{
		baseAddr = new Reg16(addr);
		opCode = theRAM.peek(addr.fetch());

		operation = opTable[opCode];
		opMode = modeTable[opCode];
		
		opLen = numBytes[opMode];

		if (opLen == 2)
		{
			oper1 = theRAM.peek(addr.fetch());
			operand = oper1;
		}
		else if (opLen == 3)
		{
			oper1 = theRAM.peek(addr.fetch());
			oper2 = theRAM.peek(addr.fetch());
			operand = 256*oper2 + oper1;
		}
		
		if (opMode == MODE_REL && operand > 127)
		{
			operand = operand-256;
		}
	}
	
	public void printHex()
	{
		HexUtil.printWord(baseAddr.getValue());
		System.out.print("- ");
		
		if (opLen == 1)
		{
			HexUtil.printByte(opCode);
			System.out.print("          ");
		}
		else if (opLen == 2)
		{
			HexUtil.printByte(opCode);
			System.out.print(" ");
			HexUtil.printByte(oper1);
			System.out.print("       ");
		}
		else if (opLen == 3)
		{
			HexUtil.printByte(opCode);
			System.out.print(" ");
			HexUtil.printByte(oper1);
			System.out.print(" ");
			HexUtil.printByte(oper2);
			System.out.print("    ");
		}
	}
	
	public void printAsm()
	{
		System.out.print(opStr[operation]);
		System.out.print("   ");
		System.out.print(modePre[opMode]);

		if (opMode == MODE_REL)
		{
			HexUtil.printWord(baseAddr.getValue() + operand + 1);
		}
		else if (opLen == 2)
		{
			HexUtil.printByte(operand);
		}
		else if (opLen == 3)
		{
			HexUtil.printWord(operand);
		}

		System.out.print(modePost[opMode]);
	}
	
	public void execute(RAM theRAM, RegSet theRegs)
	{
		
	}
	
	// The base address of the instruction
	public Reg16 baseAddr;
	
	// The instruction byte code
	public int opCode;
	public int oper1;
	public int oper2;

	// Decoded opCode -- see OP_XXX below
	public int operation;
	
	// Instruction operand
	public int operand;

	// Decoded operand type -- see Mode_XXX below
	public int opMode;
	public int opLen;
	
	public static final	int	OP_UNK =  0;
	public static final	int	OP_ADC =  1;
	public static final	int	OP_AND =  2;
	public static final	int	OP_ASL =  3;
	public static final	int	OP_BCC =  4;
	public static final	int	OP_BCS =  5;
	public static final	int	OP_BEQ =  6;
	public static final	int	OP_BIT =  7;
	public static final	int	OP_BMI =  8;
	public static final	int	OP_BNE =  9;
	public static final	int	OP_BPL = 10;
	public static final	int	OP_BRK = 11;
	public static final	int	OP_BVC = 12;
	public static final	int	OP_BVS = 13;
	public static final	int	OP_CLC = 14;
	public static final	int	OP_CLD = 15;
	public static final	int	OP_CLI = 16;
	public static final	int	OP_CLV = 17;
	public static final	int	OP_CMP = 18;
	public static final	int	OP_CPX = 19;
	public static final	int	OP_CPY = 20;
	public static final	int	OP_DEC = 21;
	public static final	int	OP_DEX = 22;
	public static final	int	OP_DEY = 23;
	public static final	int	OP_EOR = 24;
	public static final	int	OP_INC = 25;
	public static final	int	OP_INX = 26;
	public static final	int	OP_INY = 27;
	public static final	int	OP_JMP = 28;
	public static final	int	OP_JSR = 29;
	public static final	int	OP_LDA = 30;
	public static final	int	OP_LDX = 31;
	public static final	int	OP_LDY = 32;
	public static final	int	OP_LSR = 33;
	public static final	int	OP_NOP = 34;
	public static final	int	OP_ORA = 35;
	public static final	int	OP_PHA = 36;
	public static final	int	OP_PHP = 37;
	public static final	int	OP_PLA = 38;
	public static final	int	OP_PLP = 39;
	public static final	int	OP_ROL = 40;
	public static final	int	OP_ROR = 41;
	public static final	int	OP_RTI = 42;
	public static final	int	OP_RTS = 43;
	public static final	int	OP_SBC = 44;
	public static final	int	OP_SEC = 45;
	public static final	int	OP_SED = 46;
	public static final	int	OP_SEI = 47;
	public static final	int	OP_STA = 48;
	public static final	int	OP_STX = 49;
	public static final	int	OP_STY = 50;
	public static final	int	OP_TAX = 51;
	public static final	int	OP_TAY = 52;
	public static final	int	OP_TSX = 53;
	public static final	int	OP_TXA = 54;
	public static final	int	OP_TXS = 55;
	public static final	int	OP_TYA = 56;
	
	public static final int MODE_UNK =  0;	// Unkown
	public static final int MODE_IMP =  1;	// Implied
	public static final int MODE_ACC =  2;	// Accumulator
	public static final int MODE_IMM =  3;	// Immediate
	public static final int MODE_ZER =  4;	// Zero Page
	public static final int MODE_ZEX =  5;	// Zero Page,X
	public static final int MODE_ZEY =  6;	// Zero Page,Y
	public static final int MODE_ABS =  7;	// Absolute
	public static final int MODE_ABX =  8;	// Absolute,X
	public static final int MODE_ABY =  9;	// Absolute,Y
	public static final int MODE_IND = 10;	// (Indirect)
	public static final int MODE_INX = 11;	// (Indirect,X)
	public static final int MODE_INY = 12;	// (Indirect),Y
	public static final int MODE_REL = 13;	// PC Relative
	
	public static final int numBytes[] = {
		1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 2
	};

	public static final String opStr[] = {
		"???", "ADC", "AND", "ASL", "BCC", "BCS",
		"BEQ", "BIT", "BMI", "BNE", "BPL", "BRK",
		"BVC", "BVS", "CLC", "CLD", "CLI", "CLV",
		"CMP", "CPX", "CPY", "DEC", "DEX", "DEY",
		"EOR", "INC", "INX", "INY", "JMP", "JSR",
		"LDA", "LDX", "LDY", "LSR", "NOP", "ORA",
		"PHA", "PHP", "PLA", "PLP", "ROL", "ROR",
		"RTI", "RTS", "SBC", "SEC", "SED", "SEI",
		"STA", "STX", "STY", "TAX", "TAY", "TSX",
		"TXA", "TXS", "TYA"
	};
																				
	public static final String modePre[] = {
		"???", "", "A", "#$", "$", "$", "$", "$", "$", "$", "($", "($", "($", "$"
	};
	
	public static final String modePost[] = {
		"", "", "", "", "", ",X", ",Y", "", ",X", ",Y", ")", ",X)", "),Y", ""
	};
	
	
	public static final int opTable[] = {
		/*	00		01		02		03		04		05		06		07		*/
		/*	08		09		0a		0b		0c		0d		0e		0f		*/
/* 00 */	OP_BRK, OP_ORA, OP_UNK, OP_UNK, OP_UNK, OP_ORA, OP_ASL, OP_UNK,
/* 08 */	OP_PHP, OP_ORA, OP_ASL, OP_UNK, OP_UNK, OP_ORA, OP_ASL, OP_UNK,
/* 10 */	OP_BPL, OP_ORA, OP_UNK, OP_UNK, OP_UNK, OP_ORA, OP_ASL, OP_UNK,
/* 18 */	OP_CLC, OP_ORA, OP_UNK, OP_UNK, OP_UNK, OP_ORA, OP_ASL, OP_UNK,
/* 20 */	OP_JSR, OP_AND, OP_UNK, OP_UNK, OP_BIT, OP_AND, OP_ROL, OP_UNK,
/* 28 */	OP_PLP, OP_AND, OP_ROL, OP_UNK, OP_BIT, OP_AND, OP_ROL, OP_UNK,
/* 30 */	OP_BMI, OP_AND, OP_UNK, OP_UNK, OP_UNK, OP_AND, OP_ROL, OP_UNK,
/* 38 */	OP_SEC, OP_AND, OP_UNK, OP_UNK, OP_UNK, OP_AND, OP_ROL, OP_UNK,
/* 40 */	OP_RTI, OP_EOR, OP_UNK, OP_UNK, OP_UNK, OP_EOR, OP_LSR, OP_UNK,
/* 48 */	OP_PHA, OP_EOR, OP_LSR, OP_UNK, OP_JMP, OP_EOR, OP_LSR, OP_UNK,
/* 50 */	OP_BVC, OP_EOR, OP_UNK, OP_UNK, OP_UNK, OP_EOR, OP_LSR, OP_UNK,
/* 58 */	OP_CLI, OP_EOR, OP_UNK, OP_UNK, OP_UNK, OP_EOR, OP_LSR, OP_UNK,
/* 60 */	OP_RTS, OP_ADC, OP_UNK, OP_UNK, OP_UNK, OP_ADC, OP_ROR, OP_UNK,
/* 68 */	OP_PLA, OP_ADC, OP_ROR, OP_UNK, OP_JMP, OP_ADC, OP_ROR, OP_UNK,
/* 70 */	OP_BVS, OP_ADC, OP_UNK, OP_UNK, OP_UNK, OP_ADC, OP_ROR, OP_UNK,
/* 78 */	OP_SEI, OP_ADC, OP_UNK, OP_UNK, OP_UNK, OP_ADC, OP_ROR, OP_UNK,
/* 80 */	OP_UNK, OP_STA, OP_UNK, OP_UNK, OP_STY, OP_STA, OP_STX, OP_UNK,
/* 88 */	OP_DEY, OP_UNK, OP_TXA, OP_UNK, OP_STY, OP_STA, OP_STX, OP_UNK,
/* 90 */	OP_BCC, OP_STA, OP_UNK, OP_UNK, OP_STY, OP_STA, OP_STX, OP_UNK,
/* 98 */	OP_TYA, OP_STA, OP_TXS, OP_UNK, OP_UNK, OP_STA, OP_UNK, OP_UNK,
/* a0 */	OP_LDY, OP_LDA, OP_LDX, OP_UNK, OP_LDY, OP_LDA, OP_LDX, OP_UNK,
/* a8 */	OP_TAY, OP_LDA, OP_TAX, OP_UNK, OP_LDY, OP_LDA, OP_LDX, OP_UNK,
/* b0 */	OP_BCS, OP_LDA, OP_UNK, OP_UNK, OP_LDY, OP_LDA, OP_LDX, OP_UNK,
/* b8 */	OP_CLV, OP_LDA, OP_TSX, OP_UNK, OP_LDY, OP_LDA, OP_LDX, OP_UNK,
/* c0 */	OP_CPY, OP_CMP, OP_UNK, OP_UNK, OP_CPY, OP_CMP, OP_DEC, OP_UNK,
/* c8 */	OP_INY, OP_CMP, OP_DEX, OP_UNK, OP_CPY, OP_CMP, OP_DEC, OP_UNK,
/* d0 */	OP_BNE, OP_CMP, OP_UNK, OP_UNK, OP_UNK, OP_CMP, OP_DEC, OP_UNK,
/* d8 */	OP_CLD, OP_CMP, OP_UNK, OP_UNK, OP_UNK, OP_CMP, OP_DEC, OP_UNK,
/* e0 */	OP_CPX, OP_SBC, OP_UNK, OP_UNK, OP_UNK, OP_SBC, OP_INC, OP_UNK,
/* e8 */	OP_INX, OP_SBC, OP_NOP, OP_UNK, OP_CPX, OP_SBC, OP_INC, OP_UNK,
/* f0 */	OP_BEQ, OP_SBC, OP_UNK, OP_UNK, OP_UNK, OP_SBC, OP_INC, OP_UNK,
/* f8 */	OP_SED, OP_SBC, OP_UNK, OP_UNK, OP_UNK, OP_SBC, OP_INC, OP_UNK
    };

	public static final int modeTable[] = {
		/*	00		  01		02		  03		04		  05		06		  07		*/
		/*	08		  09		0a		  0b		0c		  0d		0e		  0f		*/
/* 00 */	MODE_IMP, MODE_INX, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ZER, MODE_ZER, MODE_UNK,
/* 08 */	MODE_IMP, MODE_IMM, MODE_ACC, MODE_UNK, MODE_UNK, MODE_ABS, MODE_ABS, MODE_UNK,
/* 10 */	MODE_REL, MODE_INY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ZEX, MODE_ZEX, MODE_UNK,
/* 18 */	MODE_IMP, MODE_ABY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ABX, MODE_ABX, MODE_UNK,
/* 20 */	MODE_ABS, MODE_INX, MODE_UNK, MODE_UNK, MODE_ZER, MODE_ZER, MODE_ZER, MODE_UNK,
/* 28 */	MODE_IMP, MODE_IMM, MODE_ACC, MODE_UNK, MODE_ABS, MODE_ABS, MODE_ABS, MODE_UNK,
/* 30 */	MODE_REL, MODE_INY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ZEX, MODE_ZEX, MODE_UNK,
/* 38 */	MODE_IMP, MODE_ABY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ABX, MODE_ABX, MODE_UNK,
/* 40 */	MODE_IMP, MODE_INX, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ZER, MODE_ZER, MODE_UNK,
/* 48 */	MODE_IMP, MODE_IMM, MODE_ACC, MODE_UNK, MODE_ABS, MODE_ABS, MODE_ABS, MODE_UNK,
/* 50 */	MODE_REL, MODE_INY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ZEX, MODE_ZEX, MODE_UNK,
/* 58 */	MODE_IMP, MODE_ABY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ABX, MODE_ABX, MODE_UNK,
/* 60 */	MODE_IMP, MODE_INX, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ZER, MODE_ZER, MODE_UNK,
/* 68 */	MODE_IMP, MODE_IMM, MODE_ACC, MODE_UNK, MODE_IND, MODE_ABS, MODE_ABS, MODE_UNK,
/* 70 */	MODE_REL, MODE_IMM, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ZEX, MODE_ZEX, MODE_UNK,
/* 78 */	MODE_IMP, MODE_INY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ABX, MODE_ABX, MODE_UNK,
/* 80 */	MODE_UNK, MODE_INX, MODE_UNK, MODE_UNK, MODE_ZER, MODE_ZER, MODE_ZER, MODE_UNK,
/* 88 */	MODE_IMP, MODE_UNK, MODE_IMP, MODE_UNK, MODE_ABS, MODE_ABS, MODE_ABS, MODE_UNK,
/* 90 */	MODE_REL, MODE_INY, MODE_UNK, MODE_UNK, MODE_ZEX, MODE_ZEX, MODE_ZEY, MODE_UNK,
/* 98 */	MODE_IMP, MODE_ABY, MODE_IMP, MODE_UNK, MODE_UNK, MODE_ABX, MODE_UNK, MODE_UNK,
/* a0 */	MODE_IMM, MODE_INX, MODE_IMM, MODE_UNK, MODE_ZER, MODE_ZER, MODE_ZER, MODE_UNK,
/* a8 */	MODE_IMP, MODE_IMM, MODE_IMP, MODE_UNK, MODE_ABS, MODE_ABS, MODE_ABS, MODE_UNK,
/* b0 */	MODE_REL, MODE_INY, MODE_UNK, MODE_UNK, MODE_ZEX, MODE_ZEX, MODE_ZEY, MODE_UNK,
/* b8 */	MODE_IMP, MODE_ABY, MODE_IMP, MODE_UNK, MODE_ABX, MODE_ABX, MODE_ABY, MODE_UNK,
/* c0 */	MODE_IMM, MODE_INX, MODE_UNK, MODE_UNK, MODE_ZER, MODE_ZER, MODE_ZER, MODE_UNK,
/* c8 */	MODE_IMP, MODE_IMM, MODE_IMP, MODE_UNK, MODE_ABS, MODE_ABS, MODE_ABS, MODE_UNK,
/* d0 */	MODE_REL, MODE_INY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ZEX, MODE_ZEX, MODE_UNK,
/* d8 */	MODE_IMP, MODE_ABY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ABX, MODE_ABX, MODE_UNK,
/* e0 */	MODE_IMM, MODE_INX, MODE_UNK, MODE_UNK, MODE_ZER, MODE_ZER, MODE_ZER, MODE_UNK,
/* e8 */	MODE_IMP, MODE_IMM, MODE_IMP, MODE_UNK, MODE_ABS, MODE_ABS, MODE_ABS, MODE_UNK,
/* f0 */	MODE_REL, MODE_INY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ZEX, MODE_ZEX, MODE_UNK,
/* f8 */	MODE_IMP, MODE_ABY, MODE_UNK, MODE_UNK, MODE_UNK, MODE_ABX, MODE_ABX, MODE_UNK
	};
}

