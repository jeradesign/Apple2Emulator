package	com.jera.apple2;

public class Instruction
{
	private int coverageTable[] = new int[256];
	
	public Instruction(RAM theRAM, Reg16 addr) throws BadAddressException, UnusedAddressException
	{
		this.decode(theRAM, addr);
	}
	
	public Instruction()
	{
		this.opcode = 0;
		this.operation = 0;
		this.operand = 0;
		this.opMode = 0;
	}
	
	public void decode(RAM theRAM, Reg16 addr) throws BadAddressException, UnusedAddressException
	{
		baseAddr.setValue(addr.getValue());
		opcode = theRAM.peek(addr.fetch());
		
		coverageTable[opcode]++;

		operation = opTable[opcode];
		opMode = modeTable[opcode];
		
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
			HexUtil.printByte(opcode);
			System.out.print("          ");
		}
		else if (opLen == 2)
		{
			HexUtil.printByte(opcode);
			System.out.print(" ");
			HexUtil.printByte(oper1);
			System.out.print("       ");
		}
		else if (opLen == 3)
		{
			HexUtil.printByte(opcode);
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
			HexUtil.printWord(baseAddr.getValue() + operand + 2);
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

	/*
	 *	Execute one 6502 instruction.
	 *
	 *	Theory of operation for aritmatic instructions:
	 *  * Fetch value to be operated on (register or memory location)
	 *	* Fetch operand (if applicable).
	 *	* Perform operation.
	 *	* Set status register (if applicable).
	 *
	 */
	public void execute(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		Reg8 val;

		switch (operation)
		{
		case OP_UNK:
		case OP_NOP:
			break;

		case OP_ADC:
			theRegs.aReg.adc(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_AND:
			theRegs.aReg.and(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_ASL:
			val = get8BitOperandTarget(theRAM, theRegs);
			val.asl(theRegs.pReg);
			set8BitOperandTarget(theRAM, theRegs, val);
			break;

		case OP_BCC:
			if (!theRegs.pReg.c())
			{
				followBranch(theRegs.pcReg);
			}
			break;

		case OP_BCS:
			if (theRegs.pReg.c())
			{
				followBranch(theRegs.pcReg);
			}
			break;

		case OP_BEQ:
			if (theRegs.pReg.z())
			{
				followBranch(theRegs.pcReg);
			}
			break;

		case OP_BIT:			
			theRegs.aReg.bit(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_BMI:
			if (theRegs.pReg.n())
			{
				followBranch(theRegs.pcReg);
			}
			break;

		case OP_BNE:
			if (!theRegs.pReg.z())
			{
				followBranch(theRegs.pcReg);
			}
			break;

		case OP_BPL:
			if (!theRegs.pReg.n())
			{
				followBranch(theRegs.pcReg);
			}
			break;

		case OP_BRK:
/*
			pushPC(theRAM, theRegs);
			pushP(theRAM, theRegs);
			theRegs.pReg.seb();
			theRegs.pcReg.setValue(theRAM.peek(0xfffe) + 256*theRAM.peek(0xffff));

*/
			throw new BreakException();	// BRK now entirely emulated

		case OP_BVC:
			if (!theRegs.pReg.v())
			{
				followBranch(theRegs.pcReg);
			}
			break;

		case OP_BVS:
			if (theRegs.pReg.v())
			{
				followBranch(theRegs.pcReg);
			}
			break;

		case OP_CLC:
			theRegs.pReg.clc();
			break;

		case OP_CLD:
			theRegs.pReg.cld();
			break;

		case OP_CLI:
			theRegs.pReg.cli();
			break;

		case OP_CLV:
			theRegs.pReg.clv();
			break;

		case OP_CMP:
			theRegs.aReg.cmp(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_CPX:
			theRegs.xReg.cmp(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_CPY:
			theRegs.yReg.cmp(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_DEC:
			val = get8BitOperandTarget(theRAM, theRegs);
			val.dec(theRegs.pReg);
			set8BitOperandTarget(theRAM, theRegs, val);
			break;

		case OP_DEX:
			theRegs.xReg.dec(theRegs.pReg);
			break;

		case OP_DEY:
			theRegs.yReg.dec(theRegs.pReg);
			break;

		case OP_EOR:
			theRegs.aReg.eor(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_INC:
			val = get8BitOperandTarget(theRAM, theRegs);
			val.inc(theRegs.pReg);
			set8BitOperandTarget(theRAM, theRegs, val);
			break;

		case OP_INX:
			theRegs.xReg.inc(theRegs.pReg);
			break;

		case OP_INY:
			theRegs.yReg.inc(theRegs.pReg);
			break;

		case OP_JMP:
			if (jump(get16BitOperandValue(theRAM, theRegs), theRAM, theRegs))
				while(jump(popPC(theRAM, theRegs), theRAM, theRegs))	// handle emulated returns
					;
			break;
		
		case OP_JSR:
			pushPC(theRAM, theRegs);
			if (jump(get16BitOperandValue(theRAM, theRegs), theRAM, theRegs))
				popPC(theRAM, theRegs);	// RTS for emulated call
			break;

		case OP_LDA:
			theRegs.aReg.setValue(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_LDX:
			theRegs.xReg.setValue(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_LDY:
			theRegs.yReg.setValue(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_LSR:
			val = get8BitOperandTarget(theRAM, theRegs);
			val.lsr(theRegs.pReg);
			set8BitOperandTarget(theRAM, theRegs, val);
			break;

	/*	case OP_NOP: handled above */

		case OP_ORA:
			theRegs.aReg.ora(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_PHA:
			pushByte(theRAM, theRegs, theRegs.aReg.getValue());
			break;

		case OP_PHP:
			pushByte(theRAM, theRegs, theRegs.pReg.getValue());
			break;

		case OP_PLA:
			theRegs.aReg.setValue(popByte(theRAM, theRegs));
			break;

		case OP_PLP:
			theRegs.pReg.setValue(popByte(theRAM, theRegs));
			break;

		case OP_ROL:
			val = get8BitOperandTarget(theRAM, theRegs);
			val.rol(theRegs.pReg);
			set8BitOperandTarget(theRAM, theRegs, val);
			break;

		case OP_ROR:
			val = get8BitOperandTarget(theRAM, theRegs);
			val.ror(theRegs.pReg);
			set8BitOperandTarget(theRAM, theRegs, val);
			break;

		case OP_RTI:
			theRegs.pReg.setValue(popByte(theRAM, theRegs));
			theRegs.pcReg.setValue(popPC(theRAM, theRegs));
			break;

		case OP_RTS:
			while(jump(popPC(theRAM, theRegs), theRAM, theRegs))
				;
			break;

		case OP_SBC:
			theRegs.aReg.sbc(get8BitOperandValue(theRAM, theRegs), theRegs.pReg);
			break;

		case OP_SEC:
			theRegs.pReg.sec();
			break;

		case OP_SED:
			theRegs.pReg.sed();
			break;

		case OP_SEI:
			theRegs.pReg.sei();
			break;

		case OP_STA:
			set8BitOperandTarget(theRAM, theRegs, theRegs.aReg);
			break;

		case OP_STX:
			set8BitOperandTarget(theRAM, theRegs, theRegs.xReg);
			break;

		case OP_STY:
			set8BitOperandTarget(theRAM, theRegs, theRegs.yReg);
			break;

		case OP_TAX:
			theRegs.xReg.setValue(theRegs.aReg.getValue(), theRegs.pReg);
			break;

		case OP_TAY:
			theRegs.yReg.setValue(theRegs.aReg.getValue(), theRegs.pReg);
			break;

		case OP_TSX:
			theRegs.xReg.setValue(theRegs.sReg.getValue(), theRegs.pReg);
			break;

		case OP_TXA:
			theRegs.aReg.setValue(theRegs.xReg.getValue(), theRegs.pReg);
			break;

		case OP_TXS:
			theRegs.sReg.setValue(theRegs.xReg.getValue());	// [sic]
			break;

		case OP_TYA:
			theRegs.aReg.setValue(theRegs.yReg.getValue(), theRegs.pReg);
			break;

		default:
			throw new EmulatorException("Attempted to execute invalid instruction: "
				+ Integer.toString(opcode, 16)
				+ " (" + opStr[operation] + ")");
		}
	}

    /* Follow a branch -- add relative offset to PC */
    private void followBranch(Reg16 pcReg)
    {
		pcReg.setValue(pcReg.getValue() + operand);
    }

	private Reg8 get8BitOperandTarget(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		switch (opMode)
		{
		case MODE_UNK:
			throw new BadModeException("MODE_UNK");
		case MODE_IMP:
			throw new BadModeException("MODE_IMP");
		case MODE_ACC:
			return theRegs.aReg;
		case MODE_IMM:
			throw new BadModeException("MODE_IMP");
		case MODE_ZER:	// fall through
		case MODE_ABS:
			return new Reg8(theRAM.peek(operand));
		case MODE_ZEX:	// fall through
			return new Reg8(theRAM.peek((operand + theRegs.xReg.getValue()) & 0xff));
		case MODE_ABX:
			return new Reg8(theRAM.peek(operand + theRegs.xReg.getValue()));
		case MODE_ZEY:	// fall through
			return new Reg8(theRAM.peek((operand + theRegs.yReg.getValue()) & 0xff));
		case MODE_ABY:
			return new Reg8(theRAM.peek(operand + theRegs.yReg.getValue()));
		case MODE_IND:
			throw new BadModeException("Attempted to fetch 8-bit value with MODE_IND");
		case MODE_INX:
			return new Reg8(getIndValue(theRAM, (operand + theRegs.xReg.getValue()) & 0xff, 0, 0));
		case MODE_INY:
			return new Reg8(getIndValue(theRAM, operand, 0, theRegs.yReg.getValue()));
		case MODE_REL:
			throw new BadModeException("Attempted to fetch 8-bit value with MODE_REL");
		default:
			throw new BadModeException("Attempted to fetch 8-bit value with unknown addressing mode = " + opMode);
		}
	}

	private void set8BitOperandTarget(RAM theRAM, RegSet theRegs, Reg8 val) throws EmulatorException
	{
		switch (opMode)
		{
		case MODE_UNK:
			throw new BadModeException("MODE_UNK");
		case MODE_IMP:
			throw new BadModeException("MODE_IMP");
		case MODE_ACC:
			// val already references accum
			break;
		case MODE_IMM:
			throw new BadModeException("MODE_IMM");
		case MODE_ZER:
			theRAM.poke(operand, val.getValue());
			break;
		case MODE_ABS:
			theRAM.poke(operand, val.getValue());
			break;
		case MODE_ZEX:
			theRAM.poke((operand + theRegs.xReg.getValue()) & 0xff, val.getValue());
			break;
		case MODE_ABX:
			theRAM.poke(operand + theRegs.xReg.getValue(), val.getValue());
			break;
		case MODE_ZEY:
			theRAM.poke((operand + theRegs.yReg.getValue()) & 0xff, val.getValue());
			break;
		case MODE_ABY:
			theRAM.poke(operand + theRegs.yReg.getValue(), val.getValue());
			break;
		case MODE_IND:
			throw new BadModeException("Attempted to store 8-bit value with MODE_IND");
		case MODE_INX:
			setIndValue(theRAM, (operand + theRegs.xReg.getValue()) & 0xff, 0, 0, val.getValue());
			break;
		case MODE_INY:
			setIndValue(theRAM, operand, 0, theRegs.yReg.getValue(), val.getValue());
			break;
		case MODE_REL:
			throw new BadModeException("Attempted to store 8-bit value with MODE_REL");
		default:
			throw new BadModeException("Attempted to store 8-bit value with unknown addressing mode = " + opMode);
		}
	}

	private int get8BitOperandValue(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		try
		{
			switch (opMode)
			{
			case MODE_UNK:
				throw new BadModeException("MODE_UNK");
			case MODE_IMP:
				throw new BadModeException("MODE_IMP");
			case MODE_ACC:
				throw new BadModeException("MODE_ACC");
			case MODE_IMM:
				return operand;
			case MODE_ZER:	// fall through
			case MODE_ABS:
				return theRAM.peek(operand);
			case MODE_ZEX:	// fall through
				return theRAM.peek((operand + theRegs.xReg.getValue()) & 0xff);
			case MODE_ABX:
				return theRAM.peek(operand + theRegs.xReg.getValue());
			case MODE_ZEY:	// fall through
				return theRAM.peek((operand + theRegs.yReg.getValue()) & 0xff);
			case MODE_ABY:
				return theRAM.peek(operand + theRegs.yReg.getValue());
			case MODE_IND:
				throw new BadModeException("Attempted to fetch 8-bit value with MODE_IND");
			case MODE_INX:
				return getIndValue(theRAM, (operand + theRegs.xReg.getValue()) & 0xff, 0, 0);
			case MODE_INY:
				return getIndValue(theRAM, operand, 0, theRegs.yReg.getValue());
			case MODE_REL:
				throw new BadModeException("Attempted to fetch 8-bit value with MODE_REL");
			default:
				throw new BadModeException("Attempted to fetch 8-bit value with unknown addressing mode = " + opMode);
			}
		}
		catch (UnusedAddressException e)
		{
			int result = IOEmulator.handleAddr(operand, theRAM, theRegs);
			if (result != -1)
				return result;
			else
				throw new UnusedAddressException(e.addr);
		}
	}

	private int get16BitOperandValue(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		switch (opMode)
		{
		case MODE_UNK:
			throw new BadModeException("MODE_UNK");
		case MODE_IMP:
			throw new BadModeException("MODE_IMP");
		case MODE_ACC:
			throw new BadModeException("MODE_IMP");
		case MODE_IMM:
			throw new BadModeException("MODE_IMM");
		case MODE_ZER:
			throw new BadModeException("MODE_ZER");
		case MODE_ABS:
			return operand;
		case MODE_ZEX:
			throw new BadModeException("MODE_ZEX");
		case MODE_ABX:
			throw new BadModeException("MODE_ABX");
		case MODE_ZEY:
			throw new BadModeException("MODE_ZEY");
		case MODE_ABY:
			throw new BadModeException("MODE_ABY");
		case MODE_IND:
			return theRAM.peek(operand)
				+ 256 * theRAM.peek((operand + 1) & 0xffff);
		case MODE_INX:
			throw new BadModeException("MODE_INX");
		case MODE_INY:
			throw new BadModeException("MODE_INY");
		case MODE_REL:
			throw new BadModeException("MODE_REL");
		default:
			throw new BadModeException("Attempted to fetch 16-bit value with unknown addressing mode = " + opMode);
		}
	}

	private void pushPC(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		int val = theRegs.pcReg.getValue() - 1; // 6502 hasn't inc'd PC yet
		pushByte(theRAM, theRegs, val / 256);
		pushByte(theRAM, theRegs, val % 256);
	}
	
	private void pushP(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		pushByte(theRAM, theRegs, theRegs.pReg.getValue());
	}
	
	private void pushByte(RAM theRAM, RegSet theRegs, int val) throws EmulatorException
	{
		theRAM.poke(0x100 + theRegs.sReg.getValue(), val);
		theRegs.sReg.decNoTest();
	}
	
	private int popByte(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		theRegs.sReg.incNoTest();
		int val = theRAM.peek(0x100 + theRegs.sReg.getValue());
		return val;
	}
	
	private int popPC(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		int val = popByte(theRAM, theRegs) + 256 * popByte(theRAM, theRegs);
		return (val + 1) & 0xffff;	// value on stack points to last byte of JSR
	}
	
	private int getIndValue(RAM theRAM, int addr, int preOff, int postOff) throws EmulatorException
	{
		int loByte = theRAM.peek(addr+preOff);
		int hiByte = theRAM.peek(addr+preOff+1);
		
		addr = loByte + 256*hiByte;
		
		return theRAM.peek(addr+postOff);
	}
	
	private void setIndValue(RAM theRAM, int addr, int preOff, int postOff, int val) throws EmulatorException
	{
		int loByte = theRAM.peek(addr+preOff);
		int hiByte = theRAM.peek(addr+preOff+1);
		
		addr = loByte + 256*hiByte;
		
		theRAM.poke(addr+postOff, val);
	}
	
	boolean jump(int addr, RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		if (DEBUG)
		{
			System.out.print("-->");
			theRegs.pcReg.print();
			System.out.println();
		}

		if (addr >= 0xf000 && addr <= 0xffff && !theRAM.validAddress(addr))
		{
			return ROMEmulator.handleAddr(addr, theRAM, theRegs);
		}
		else
		{
			theRegs.pcReg.setValue(addr);
			return false;
		}
    }

	public void printCoverage()
	{
		for (int i=0; i<256; i++)
		{
			HexUtil.printByte(i);
			System.out.println(" - " + opStr[opTable[i]] + " - " + coverageTable[i]);
		}
	}
	
	/* INSTANCE VARIABLES ------------------------------------------- */
	
	public static final boolean DEBUG = false;
	
	// The base address of the instruction
	public Reg16 baseAddr = new Reg16(0);
	
	// The instruction byte code
	public int opcode;
	public int oper1;
	public int oper2;

	// Decoded opcode -- see OP_XXX below
	public int operation;
	
	// Instruction operand
	public int operand;

	// Decoded operand type -- see Mode_XXX below
	public int opMode;
	public int opLen;
	
	/* CONSTANTS -------------------------------------------------- */
	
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
		1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 2, 2, 2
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

