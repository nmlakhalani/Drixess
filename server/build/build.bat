javac Piece.java
javac Position.java
javac ServerTime.java
move Piece.class com/drixess/lang/
move Position.class com/drixess/lang/
move ServerTime.class com/drixess/tools/
jar -cvf build.jar com

javac -cp "build.jar" Server.java
move Server.class com/drixess/
jar -cvf build.jar com

javac Main.java
move Main.class com/drixess/
jar -cvf build.jar com

jar -cvfe build.jar com/drixess/Server com
