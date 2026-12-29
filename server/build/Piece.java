package com.drixess.lang;

public enum Piece {
	
	KING(0),
	QUEEN(1),
	
	KNIGHT_RIGHT(2),
	BISHOP_RIGHT(3),
	ROOK_RIGHT(4),
	
	KNIGHT_LEFT(5),
	BISHOP_LEFT(6),
	ROOK_LEFT(7),
	
	PAWN_A(8),
	PAWN_B(9),
	PAWN_C(10),
	PAWN_D(11),
	PAWN_E(12),
	PAWN_F(13),
	PAWN_G(14),
	PAWN_H(15),
	
	NUL;
	
	int index;
	
	Piece() { }
	
	Piece(int index) {
		this.index=index;
	}
	
	public int getIndex() {
		return this.index;
	}
	
}