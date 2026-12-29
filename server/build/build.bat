javac Piece.java
javac Position.java
move Piece.class com/drixess/lang/
move Position.class com/drixess/lang/
jar -cvf build.jar com

javac -cp "build.jar" Server.java
move Server.class com/drixess/
jar -cvf build.jar com

javac Main.java
move Main.class com/drixess/
jar -cvf build.jar com
