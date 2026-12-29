package com.drixess;

//core libs
import java.net.ServerSocket;
import java.net.InetAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.Socket;
import java.net.URI;
import java.net.URL;
import java.net.HttpURLConnection;
import java.util.UUID;
import java.util.HashMap;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ConcurrentHashMap;
//native libs
import com.drixess.Main;
import com.drixess.lang.Position;

public class Server {
	
	OutputStream out=null;
	ConcurrentHashMap<String, Main> idList=new ConcurrentHashMap<>();
	
	public void setWriter(OutputStream out) {
		this.out=out;
	}
	
	public static String getTemplate(String linkString) {
		String line=null;
		StringBuilder build=new StringBuilder();
		try {
			URI indicator=URI.create(linkString);
			URL link=indicator.toURL();
		
			HttpURLConnection conn=(HttpURLConnection)link.openConnection();
			conn.setRequestMethod("GET");

			BufferedReader in=new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
			while((line=in.readLine())!=null) {
				build.append(line).append("\n");
			}
			in.close();
		} catch(Exception e) {
			System.out.println("An Error Occurred");
		}
		
		return line;
	}
	
	public String uidGenerator() {
		String hold=UUID.randomUUID().toString();
		if(this.idList.get(hold)!=null) hold=uidGenerator(); 
		return hold;
	}
	
	public static void main(String[] args) {
		
		HashMap<Integer, Boolean> threadMetadata=new HashMap<>();

		Server serv=new Server();
		int port=Integer.parseInt(System.getenv().getOrDefault("PORT", "8000"));
		final ExecutorService pool=Executors.newFixedThreadPool(50);
		
		try(ServerSocket ss=new ServerSocket(port, 100, InetAddress.getByName("0.0.0.0"))) {
			System.out.println("Server started...");
			while(true) {
				Socket s=ss.accept();
				pool.execute(() -> {
					BufferedReader br=null;
					try {
						br=new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
						OutputStream out=s.getOutputStream();

                        String requestLine=br.readLine();
                        if (requestLine==null) return;

                        String[] requestParts=requestLine.split(" ");
                        if (requestParts.length<2) return;
                        
                        String method=requestParts[0];
                        String path=requestParts[1];

                        int contentLength = 0;
                        String line;
                        while ((line=br.readLine())!=null && !line.isEmpty()) {
                            if (line.toLowerCase().startsWith("content-length:")) {
                                contentLength=Integer.parseInt(line.substring(15).trim());
                            }
                        }

                        String body="";
                        if (contentLength>0) {
                            char[] charBuffer=new char[contentLength];
                            int read=0;
                            while (read<contentLength) {
                                int result=br.read(charBuffer, read, contentLength-read);
                                if (result==-1) break;
                                read+=result;
                            }
                            body=new String(charBuffer);
                        }
						serv.setWriter(out);
						serv.handle(path, body, method);
					} catch(Exception e) {
						System.out.println("Error Handling Request...");
					}
				});
			}
		} catch(Exception e) {
			System.out.println("Something went wrong...");
		}
		
	}
	
	public void handle(String path, String body, String method) {
		if (method.equals("OPTIONS")) {
            sendResponse("200 OK", "", "text/plain");
        } else if (method.equals("GET")) {
            doGet(path);
        } else {
            sendResponse("405 Method Not Allowed", "Method not supported.", "text/plain");
        }
	}
	
	public static String contactInstance(Main roomInstance, String from, String to) {
		int fromRow=from.charAt(2);
		int fromCol=from.charAt(4);
		int toRow=to.charAt(2);
		int toCol=to.charAt(4);
		if(fromRow<0x00000031 || fromRow>0x00000038) return null;
		if(fromCol<0x00000061 || fromCol>0x00000068) return null;
		if(toRow<0x00000031 || toRow>0x00000038) return null;
		if(toCol<0x00000061 || toCol>0x00000068) return null;
		Position posFrom=new Position(fromRow, fromCol);
		Position posTo=new Position(toRow, toCol);
		return roomInstance.run(posFrom, posTo);
	}
	
	public void doGet(String path) {
		if(path.equals("/join-room/")) {
			
		} else {
			if(idList.get(path.substring(1, path.indexOf("-")))!=null) {
				
			} else {
				
			}
		}
	}
	
	public void sendResponse(String status, String body, String type) {
		try {
			byte[] bodyBytes=body.getBytes(StandardCharsets.UTF_8);
	
			//1. Send Headers first
			StringBuilder header=new StringBuilder();
			header.append("HTTP/1.1 ").append(status).append("\r\n");
			header.append("Content-Type: ").append(type).append("; charset=UTF-8\r\n");
			header.append("Content-Length: ").append(bodyBytes.length).append("\r\n");
			header.append("Connection: close\r\n");
			header.append("\r\n");

			out.write(header.toString().getBytes(StandardCharsets.US_ASCII));
			
			//2. Write the body in smaller chunks (e.g., 8KB at a time)
			//This prevents the "502" by keeping the TCP window busy
			int offset=0;
			int chunkSize=8192;
			int length;
			while(offset<bodyBytes.length) {
				length=Math.min(chunkSize, bodyBytes.length - offset);
				this.out.write(bodyBytes, offset, length);
				offset+=length;
				this.out.flush(); //Force the proxy to see the data moving
			}
			
		} catch (Exception e) {
			System.err.println("Failed to send large response: " + e.getMessage());
		}
	}
	
}
