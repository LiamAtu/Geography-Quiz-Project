import java.io.*;
import java.net.*;
import java.util.Scanner;
public class Requester{
	Socket requestSocket;
	ObjectOutputStream out;
 	ObjectInputStream in;
 	String message;   // what the server sent
 	String typed;     // what the user typed
 	Scanner input;
	Requester(){
		
		input = new Scanner(System.in);
	}
	void run()
	{
		try{
			//1. creating a socket to connect to the server
			
			requestSocket = new Socket("127.0.0.1", 2004);
			System.out.println("Connected to localhost in port 2004");
			//2. get Input and Output streams
			out = new ObjectOutputStream(requestSocket.getOutputStream());
			out.flush();
			in = new ObjectInputStream(requestSocket.getInputStream());
			
			
			// ----- Before the loop: the username -----
			
			// Server asks: Please enter your username:
			message = (String) in.readObject();
			System.out.println(message);
			
			// We send the username
			typed = input.nextLine();
			sendMessage(typed);
			
			// Server replies with either "Welcome..." or an ERROR
			message = (String) in.readObject();
			System.out.println(message);
			
			// While the server says ERROR, send another username
			while (message.startsWith("ERROR")) {
				typed = input.nextLine();
				sendMessage(typed);
				
				message = (String) in.readObject();
				System.out.println(message);
			}
			
			// Server sends the menu: Choose 1 to add 3 numbers or 2 to multiply 2 numbers:
			message = (String) in.readObject();
			System.out.println(message);
			
			
			// ----- The calculator loop -----
			String choice;
			String again;
			do {
				
				// Send our choice of 1 or 2
				choice = input.nextLine();
				sendMessage(choice);
				
				// Server replies with "Enter Number 1:" or an ERROR
				message = (String) in.readObject();
				System.out.println(message);
				
				while (message.startsWith("ERROR")) {
					choice = input.nextLine();
					sendMessage(choice);
					
					message = (String) in.readObject();
					System.out.println(message);
				}
				
				// Now send the numbers (3 for option 1, 2 for option 2)
				int howMany = 2;
				if (choice.equals("1")) {
					howMany = 3;
				}
				
				for (int i = 0; i < howMany; i++) {
					
					// Send a number
					typed = input.nextLine();
					sendMessage(typed);
					
					// Server replies with the next prompt, the answer, or an ERROR
					message = (String) in.readObject();
					System.out.println(message);
					
					while (message.startsWith("ERROR")) {
						typed = input.nextLine();
						sendMessage(typed);
						
						message = (String) in.readObject();
						System.out.println(message);
					}
				}
				
				// message is now "The Answer is ..."
				
				// Server asks: Choose 1 to continue or 2 to stop:
				message = (String) in.readObject();
				System.out.println(message);
				
				// Send 1 or 2
				again = input.nextLine();
				sendMessage(again);
				
				// Server replies with the menu again, "Goodbye", or an ERROR
				message = (String) in.readObject();
				System.out.println(message);
				
				while (message.startsWith("ERROR")) {
					again = input.nextLine();
					sendMessage(again);
					
					message = (String) in.readObject();
					System.out.println(message);
				}
				
			} while(!again.equals("2"));
		}
		catch(UnknownHostException unknownHost){
			System.err.println("You are trying to connect to an unknown host!");
		}
		catch(IOException ioException){
			ioException.printStackTrace();
		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		finally{
			//4: Closing connection
			try{
				in.close();
				out.close();
				requestSocket.close();
			}
			catch(IOException ioException){
				ioException.printStackTrace();
			}
		}
	}
	void sendMessage(String msg)
	{
		try{
			out.writeObject(msg);
			out.flush();
			//System.out.println("client>" + msg);
		}
		catch(IOException ioException){
			ioException.printStackTrace();
		}
	}
	public static void main(String args[])
	{
		Requester client = new Requester();
		client.run();
	}
}