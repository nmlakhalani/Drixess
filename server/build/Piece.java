package com.drixess.lang;

public enum Piece {
	
	KING(0, "&#265A"),
	QUEEN(1, "&#265B"),
	
	KNIGHT_RIGHT(2, "&#265D"),
	BISHOP_RIGHT(3, "&#265E"),
	ROOK_RIGHT(4, "&#265C"),
	
	KNIGHT_LEFT(5, "&#265D"),
	BISHOP_LEFT(6, "&#265E"),
	ROOK_LEFT(7, "&#265C"),
	
	PAWN_A(8, "&#265F"),
	PAWN_B(9, "&#265F"),
	PAWN_C(10, "&#265F"),
	PAWN_D(11, "&#265F"),
	PAWN_E(12, "&#265F"),
	PAWN_F(13, "&#265F"),
	PAWN_G(14, "&#265F"),
	PAWN_H(15, "&#265F"),
	
	NUL;
	
	int index;
	String htmlEqu;
	
	Piece() { }
	
	Piece(int index, String htmlEqu) {
		this.index=index;
		this.htmlEqu=htmlEqu;
	}
	
	public int getIndex() {
		return this.index;
	}
	
	public String getHtmlEqu() {
		return this.htmlEqu;
	}
	
}