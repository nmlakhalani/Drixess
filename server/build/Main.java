package com.drixess;

//java packages
import java.util.ArrayList;

//native libs
import com.drixess.Server;
import com.drixess.lang.Piece;
import com.drixess.lang.Position;
import com.drixess.tools.ServerTime;

/*
	development notes:
	quick: make sure to check dynamic/time_update.js first...
	quick: also check dynamic/fetch.html
*/

public class Main {
	
	private ArrayList<Piece> whiteDefeated;
	private ArrayList<Piece> blackDefeated;
	private Piece[][] board;
	private Position[] whiteMap;
	private Position[] blackMap;
	private ServerTime originTime;
	private int[] blackTime;
	private int[] whiteTime;
	//waiting turn's page
	private volatile String resolvedPage=null;
	
	private final static String activeJSLink="drixess.vercel.app/dynamic/scripts/board.js";
	private final static String passiveJSLink="drixess.vercel.app/dynamic/scripts/board_inactive.js";
	
	public Main() {
		//other 15 pieces (excluding king) + promoted pawns (can be 8 at max) = 23
		this.whiteDefeated=new ArrayList<>();
		this.blackDefeated=new ArrayList<>();
		this.board=new Piece[8][];
		for(int i=0; i<this.board.length; i++) this.board[i]=new Piece[8];
		setDefaultPos();
		this.whiteKingForbiddenFrom=new ArrayList<>();
		this.blackKingForbiddenFrom=new ArrayList<>();
	}
	
	public void setOriginTime() {
		this.originTime=ServerTime.now();
	}
	
	private void setDefaultPos() {
		this.whiteMap=new Position[16];
		this.blackMap=new Position[16];
		Position p=null;
		p=new Position('1', 'a');
		this.whiteMap[Piece.ROOK_RIGHT.getIndex()]	=p;
		p=new Position('8', 'a');
		this.blackMap[Piece.ROOK_LEFT.getIndex()]	=p;
		p=new Position('1', 'b');
		this.whiteMap[Piece.BISHOP_RIGHT.getIndex()]=p;
		p=new Position('8', 'b');
		this.blackMap[Piece.BISHOP_LEFT.getIndex()]	=p;
		p=new Position('1', 'c');
		this.whiteMap[Piece.KNIGHT_RIGHT.getIndex()]=p;
		p=new Position('8', 'c');
		this.blackMap[Piece.KNIGHT_LEFT.getIndex()]	=p;
		p=new Position('1', 'e');
		this.whiteMap[Piece.KING.getIndex()]		=p;
		p=new Position('8', 'd');
		this.blackMap[Piece.KING.getIndex()]		=p;
		p=new Position('1', 'd');
		this.whiteMap[Piece.QUEEN.getIndex()]		=p;
		p=new Position('8', 'e');
		this.blackMap[Piece.QUEEN.getIndex()]		=p;
		p=new Position('1', 'f');
		this.whiteMap[Piece.KNIGHT_RIGHT.getIndex()]=p;
		p=new Position('8', 'f');
		this.blackMap[Piece.KNIGHT_LEFT.getIndex()]	=p;
		p=new Position('1', 'g');
		this.whiteMap[Piece.BISHOP_RIGHT.getIndex()]=p;
		p=new Position('8', 'g');
		this.blackMap[Piece.BISHOP_LEFT.getIndex()]	=p;
		p=new Position('1', 'h');
		this.whiteMap[Piece.ROOK_RIGHT.getIndex()]	=p;
		p=new Position('8', 'h');
		this.blackMap[Piece.ROOK_LEFT.getIndex()]	=p;
		p=new Position('2', 'a');
		this.whiteMap[Piece.PAWN_A.getIndex()]		=p;
		p=new Position('7', 'h');
		this.blackMap[Piece.PAWN_A.getIndex()]		=p;
		p=new Position('2', 'b');
		this.whiteMap[Piece.PAWN_B.getIndex()]		=p;
		p=new Position('7', 'g');
		this.blackMap[Piece.PAWN_B.getIndex()]		=p;
		p=new Position('2', 'c');
		this.whiteMap[Piece.PAWN_C.getIndex()]		=p;
		p=new Position('7', 'f');
		this.blackMap[Piece.PAWN_C.getIndex()]		=p;
		p=new Position('2', 'd');
		this.whiteMap[Piece.PAWN_D.getIndex()]		=p;
		p=new Position('7', 'e');
		this.blackMap[Piece.PAWN_D.getIndex()]		=p;
		p=new Position('2', 'e');
		this.whiteMap[Piece.PAWN_E.getIndex()]		=p;
		p=new Position('7', 'd');
		this.blackMap[Piece.PAWN_E.getIndex()]		=p;
		p=new Position('2', 'f');
		this.whiteMap[Piece.PAWN_F.getIndex()]		=p;
		p=new Position('7', 'c');
		this.blackMap[Piece.PAWN_F.getIndex()]		=p;
		p=new Position('2', 'g');
		this.whiteMap[Piece.PAWN_G.getIndex()]		=p;
		p=new Position('7', 'b');
		this.blackMap[Piece.PAWN_G.getIndex()]		=p;
		p=new Position('2', 'h');
		this.whiteMap[Piece.PAWN_H.getIndex()]		=p;
		p=new Position('7', 'a');
		this.blackMap[Piece.PAWN_H.getIndex()]		=p;
		updateBoard();
	}
	
	public String getResolvedPage() {
		if(this.resolvedPage!=null) return this.resolvedPage;
		return null;
	}
	
	private String[] getResultHTML() {
		ArrayList<String> whiteIds=new ArrayList<>();
		ArrayList<String> blackIds=new ArrayList<>();
		String[] retObj=new String[2];
		//Server.getTemplate(String link);
		StringBuilder sb=null;
		String temp=null;
		String whiteBoard=Server.getTemplate("drixess.vercel.app/dynamic/pages/board_white.html");
		String blackBoard=Server.getTemplate("drixess.vercel.app/dynamic/pages/board_black.html");
		for(int i=0; i<8; i++) {
			for(int j=0; j<8; j++) {
				//construct the "{{r-c-}}" string
				sb=new StringBuilder();
				sb.append("{{r");
				sb.append((char)(49+i));
				sb.append("c");
				sb.append((char)(97+j));
				sb.append("}}");
				if(this.board[i][j]!=Piece.NUL) {
					temp=sb.toString();
					if(this.whiteMap[this.board[i][j].getIndex()].equals(new Position(49+i, 97+j))) 
							whiteIds.add("#"+temp.substring("{{".length()+temp.lastIndexOf("}}")));
					if(this.blackMap[this.board[i][j].getIndex()].equals(new Position(49+i, 97+j))) 
							blackIds.add("#"+temp.substring("{{".length()+temp.lastIndexOf("}}")));
					whiteBoard=whiteBoard.replace(temp, this.board[i][j].getHtmlEqu());
					blackBoard=blackBoard.replace(temp, this.board[i][j].getHtmlEqu());
				} else {
					//let the cells which are empty be empty...
					whiteBoard=whiteBoard.replace(temp, "");
					blackBoard=blackBoard.replace(temp, "");
				}
				sb=null; //mark it for GC
			}
		}
		//now make sure that we use the whiteIds and blackIds to "{{white}}",
		//and "{{black}}" respectively...
		sb=new StringBuilder();
		for(int k=0; k<whiteIds.size(); k++) {
			sb.append(whiteIds.get(k));
			if(k!=(blackIds.size()-1)) sb.append(", ");
		}
		whiteBoard=whiteBoard.replace("{{white}}", sb.toString());
		blackBoard=blackBoard.replace("{{white}}", sb.toString());
		sb=new StringBuilder();
		for(int l=0; l<blackIds.size(); l++)  {
			sb.append(blackIds.get(l));
			if(l!=(blackIds.size()-1)) sb.append(", ");
		}
		whiteBoard=whiteBoard.replace("{{black}}", sb.toString());
		blackBoard=blackBoard.replace("{{black}}", sb.toString());
		//resolve "{{white_king}}"
		sb=new StringBuilder();
		sb.append("r");
		sb.append((char)whiteMap[Piece.KING.getIndex()].getRow());
		sb.append("c");
		sb.append((char)whiteMap[Piece.KING.getIndex()].getCol());
		whiteBoard=whiteBoard.replace("{{white_king}}", sb.toString());
		blackBoard=blackBoard.replace("{{white_king}}", sb.toString());
		//resolve "{{black_king}}"
		sb=new StringBuilder();
		sb.append("r");
		sb.append((char)blackMap[Piece.KING.getIndex()].getRow());
		sb.append("c");
		sb.append((char)blackMap[Piece.KING.getIndex()].getCol());
		whiteBoard=whiteBoard.replace("{{black_king}}", sb.toString());
		blackBoard=blackBoard.replace("{{black_king}}", sb.toString());
		//resolve "{{board_js}}"
		if(isWhiteTurn) {
			whiteBoard=whiteBoard.replace("{{board_js}}", Main.activeJSLink);
			blackBoard=blackBoard.replace("{{board_js}}", Main.passiveJSLink);
		}
		if(!isWhiteTurn) {
			whiteBoard=whiteBoard.replace("{{board_js}}", Main.passiveJSLink);
			blackBoard=blackBoard.replace("{{board_js}}", Main.activeJSLink);
		}
		retObj[0]=whiteBoard;
		retObj[1]=blackBoard;
		return retObj;
	}
	
	private static boolean isBlackCell(Position cell) {
		if(((cell.getRow()%2)==0 && (cell.getCol()%2)==0) ||
			((cell.getRow()%2)!=0 && (cell.getCol()%2)!=0)) return true;
		return false;
	}
	
	private static boolean isWhiteCell(Position cell) {
		if(((cell.getRow()%2)!=0 && (cell.getCol()%2)==0) ||
			((cell.getRow()%2)==0 && (cell.getCol()%2)!=0)) return true;
		return false;
	}
	
	private static boolean isValidKingsMove(Position from, Position to) {
		if(((from.getRow()-1)==to.getRow()) && ((from.getCol()-1)==to.getCol())) return true; //north-west
		if(((from.getRow()-1)==to.getRow()) && ((from.getCol()	)==to.getCol())) return true; //north
		if(((from.getRow()-1)==to.getRow()) && ((from.getCol()+1)==to.getCol())) return true; //north-east
		if(((from.getRow()	)==to.getRow()) && ((from.getCol()-1)==to.getCol())) return true; //west
		if(((from.getRow()	)==to.getRow()) && ((from.getCol()+1)==to.getCol())) return true; //east
		if(((from.getRow()+1)==to.getRow()) && ((from.getCol()-1)==to.getCol())) return true; //south-west
		if(((from.getRow()+1)==to.getRow()) && ((from.getCol()	)==to.getCol())) return true; //south
		if(((from.getRow()+1)==to.getRow()) && ((from.getCol()+1)==to.getCol())) return true; //south-east
		return false;
	}
	
	private boolean isValidQueensMove(Position from, Position to) {
		if(isValidDiagonalMove(from, to) ||
			isValidStraightMove(from, to)) return true;
		return false;
	}
	
	private static boolean isValidPawnsMove(Position from, Position to) {
		
		return false;
	}
	
	private boolean isValidDiagonalMove(Position from, Position to) {
		if(!((Main.isWhiteCell(from) && Main.isWhiteCell(to)) ||
			(Main.isBlackCell(from) && Main.isBlackCell(to)))) return false;
		int result=(from.getCol()-to.getCol())/(from.getRow()-to.getRow());
		int x=0, y=0;
		boolean isBlocked=false;
		//make sure that no piece in the path
		if((to.getRow()<from.getRow()) && (to.getCol()<from.getCol())) {
			// -, - => north-west
			x=49-(from.getRow()-1);
			y=97-(from.getCol()-1);
			while(x>to.getRow() && y>to.getCol()) {
				if(board[x][y]!=Piece.NUL) { isBlocked=true; break; }
				x--;
				y--;
			}
			if(isBlocked) return false;
		} else
		if((to.getRow()<from.getRow()) && (to.getCol()>from.getCol())) {
			// +, - => south-west
			x=49-(from.getRow()+1);
			y=97-(from.getCol()-1);
			while(x<to.getRow() && y>to.getCol()) {
				if(board[x][y]!=Piece.NUL) { isBlocked=true; break; }
				x++;
				y--;
			}
			if(isBlocked) return false;
		} else
		if((to.getRow()>from.getRow()) && (to.getCol()<from.getCol())) {
			// -, + => north-east
			x=49-(from.getRow()-1);
			y=97-(from.getCol()+1);
			while(x>to.getRow() && y<to.getCol()) {
				if(board[x][y]!=Piece.NUL) { isBlocked=true; break; }
				x--;
				y++;
			}
			if(isBlocked) return false;
		} else
		if((to.getRow()>from.getRow()) && (to.getCol()>from.getCol())) {
			// +, + => south-east
			x=49-(from.getRow()-1);
			y=97-(from.getCol()-1);
			while(x<to.getRow() && y<to.getCol()) {
				if(board[x][y]!=Piece.NUL) { isBlocked=true; break; }
				x++;
				y++;
			}
			if(isBlocked) return false;
		}
		if(result==1 || result==-1) return true;
		return false;
	}
	
	private boolean isValidStraightMove(Position from, Position to) {
		boolean isBlocked=false;
		int x=0, y=0;
		while(true) {
			if((from.getRow()==to.getRow()) &&
				(from.getCol()!=to.getCol())) {
				x=49-from.getRow();
				if(to.getCol()<from.getCol()) {
					y=97-(from.getCol()-1);
					if(board[x][y]!=Piece.NUL) { isBlocked=true; break; }
					y--;
				}
				if(to.getCol()>from.getCol()) {
					y=97-(from.getCol()+1);
					if(board[x][y]!=Piece.NUL) { isBlocked=true; break; }
					y++;
				}
			} else
			if((from.getRow()!=to.getRow()) &&
				(from.getCol()==to.getCol())) {
				y=97-from.getCol();
				if(to.getCol()<from.getCol()) {
					x=49-(from.getRow()-1);
					if(board[x][y]!=Piece.NUL) { isBlocked=true; break; }
					x--;
				}
				if(to.getCol()>from.getCol()) {
					x=49-(from.getRow()+1);
					if(board[x][y]!=Piece.NUL) { isBlocked=true; break; }
					x++;
				}
			}
		}
		if(isBlocked) return false;
		if((from.getRow()==to.getRow()) ||
			(from.getCol()==to.getCol())) return true;
		return false;	
	}
	
	private boolean isKingAffected(boolean forWhite) {
		return false;
	}
	
	private static boolean isValidHalfMove(Position from, Position to) {
		if((from.getRow()>to.getRow()) && (from.getCol()<to.getCol())) {
			//-1, 3
			if((to.getRow()-from.getRow())==-1 &&
				(to.getCol()-from.getCol())==2) return true;
			//-3, 1
			if((to.getRow()-from.getRow())==-2 &&
				(to.getCol()-from.getCol())==1) return true;
		} else
		if((from.getRow()>to.getRow()) && (from.getCol()>to.getCol())) {
			//-1, -3
			if((to.getRow()-from.getRow())==-1 &&
				(to.getCol()-from.getCol())==-2) return true;
			//-3, -1
			if((to.getRow()-from.getRow())==-2 &&
				(to.getCol()-from.getCol())==-1) return true;
		} else
		if((from.getRow()<to.getRow()) && (from.getCol()>to.getCol())) {
			//1, -3
			if((to.getRow()-from.getRow())==1 &&
				(to.getCol()-from.getCol())==-2) return true;
			//3, -1
			if((to.getRow()-from.getRow())==2 &&
				(to.getCol()-from.getCol())==-1) return true;
		} else
		if((from.getRow()<to.getRow()) && (from.getCol()<to.getCol())) {
			//1, 3
			if((to.getRow()-from.getRow())==1 &&
				(to.getCol()-from.getCol())==2) return true;
			//3, 1
			if((to.getRow()-from.getRow())==2 &&
				(to.getCol()-from.getCol())==1) return true;
		}
		return false;
	}
	
	private void updateBoard() {
		for(int i=0; i<8; i++) {
			for(int j=0; j<8; j++) {
				this.board[i][j]=Piece.NUL;
			}
		}
		Position a=null;
		Position b=null;
		for(Piece p:Piece.values()) {
			a=whiteMap[p.getIndex()];
			b=blackMap[p.getIndex()];
			if(a!=null) {
				this.board[a.getRow()][a.getCol()]=p;
			}
			if(b!=null) {
				this.board[b.getRow()][b.getCol()]=p;
			}
		}
	}
	
	private boolean isFirstCall=true;
	private boolean isWhiteTurn=true;
	//for Castle
	private boolean hasWhiteCastled=false;
	private boolean hasBlackCastled=false;
	//for CheckMate & Check...
	private Position whiteKingPos=null;
	private Position blackKingPos=null;
	private ArrayList<Position> whiteKingForbiddenFrom;
	private ArrayList<Position> blackKingForbiddenFrom;
	
	
	public String run(Position from, Position to) {
		this.resolvedPage=null;
		String retPage=null;
		Piece fromPiece=this.board[49-from.getRow()][97-from.getCol()];
		Piece toPiece=this.board[49-to.getRow()][97-to.getCol()];
		boolean isToDefeated=false;
		
		if(fromPiece==Piece.NUL) return null; //can't be an empty cell...
		//validity check
		Position tempPos=null;
		if(isWhiteTurn) tempPos=this.whiteMap[fromPiece.getIndex()];
		if(!isWhiteTurn) tempPos=this.blackMap[fromPiece.getIndex()];
		if(from.equals(tempPos) ||
			from.equals(tempPos)) return null; /*a white can only move it's own piece,
			applies equally to the black, as well...*/
		tempPos=null; //mark for GC
		
		if(isFirstCall) { isFirstCall=false; /* do something */ }
		
		if(fromPiece==Piece.KNIGHT_LEFT || fromPiece==Piece.KNIGHT_RIGHT) {
			Main.isValidHalfMove(from, to);
			
		}
		if(fromPiece==Piece.BISHOP_LEFT || fromPiece==Piece.BISHOP_RIGHT) {
			isValidDiagonalMove(from, to);
			
		}
		if(fromPiece==Piece.ROOK_LEFT || toPiece==Piece.ROOK_RIGHT) {
			isValidStraightMove(from, to);
			
		}
		if(fromPiece==Piece.QUEEN) {
			isValidQueensMove(from, to);
			
		}
		if(fromPiece==Piece.KING) {
			if(isValidKingsMove(from, to)) {
				//don't let king close to each other
				if((isWhiteTurn && isValidKingsMove(to, blackKingPos)) ||
					(!isWhiteTurn && isValidKingsMove(to, whiteKingPos))) return null;
				//mark the piece for removal
				if(toPiece!=Piece.NUL) { isToDefeated=true; }
				
			}
		}
		if(fromPiece.getIndex()>=8 && fromPiece.getIndex()<=15) {
			if(isValidPawnsMove(from, to)) {
				
			}
		}
		
		//Check checker
		
		
		//CheckMate checker
		
		
		//StaleMate checker
		
		
		//Castle checker
		if(!hasBlackCastled) {
			
		}
		
		if(!hasWhiteCastled) {
			
		}
		
		//Enpassion checker
		
		
		//Two Move Pawn checker
		
		
		//50 Move No Pawn Used, Draw checker
		
		
		//Threefold Draw checker
		
		
		//Pawn Promotion checker
		
		if(isToDefeated) {
			isToDefeated=false;
		}
		
		if(!isWhiteTurn) { isWhiteTurn=true; return retPage; }
		if(isWhiteTurn) { isWhiteTurn=false; return retPage; }
		return null;
	}
	
}
