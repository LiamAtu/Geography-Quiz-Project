import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ServerThread extends Thread {
	
	private Socket socket;
	private ObjectOutputStream out;
	private ObjectInputStream in;
	private String message;
	private String clientName;
	public ServerThread(Socket s)
	{
		socket = s;
	}
	
	public void run()
	{
	
		System.out.println("Connection received from " + socket.getInetAddress().getHostName());
		//3. get Input and Output streams
		
		try
		{
			out = new ObjectOutputStream(socket.getOutputStream());
			out.flush();
			in = new ObjectInputStream(socket.getInputStream());
			
			// Username - keep asking until it is more than 3 characters
			sendMessage("Please enter your username:", false);
			clientName = (String) in.readObject();
			while (clientName.trim().length() <= 3) {
				sendMessage("ERROR - Username must be more than 3 characters. Please enter your username:", false);
				clientName = (String) in.readObject();
			}
			clientName = clientName.trim();
			
			sendMessage("Welcome to the server, " + clientName, false);
			
			do {
				int total = 0;
				int number = 0;
				
				// Menu - keep asking until the answer is 1 or 2
				sendMessage("Choose 1 to add 3 numbers or 2 to multiply 2 numbers:", false);
				message = (String) in.readObject();
				while (!message.equals("1") && !message.equals("2")) {
					sendMessage("ERROR - Please enter only 1 or 2. Choose 1 to add 3 numbers or 2 to multiply 2 numbers:", false);
					message = (String) in.readObject();
				}
				
				if (message.equals("1")) {
					for (int i = 0; i < 3; i++) {
						sendMessage("Enter Number " + (i+1) + ":", false);
						boolean valid = false;
						while (!valid) {
							message = (String) in.readObject();
							try {
								number = Integer.parseInt(message);
								valid = true;
							}
							catch (NumberFormatException e) {
								sendMessage("ERROR - That is not a number. Enter Number " + (i+1) + ":", false);
							}
						}
						total += number;
					}
				}
				else {
					total = 1;
					for (int i = 0; i < 2; i++) {
						sendMessage("Enter Number " + (i+1) + ":", false);
						boolean valid = false;
						while (!valid) {
							message = (String) in.readObject();
							try {
								number = Integer.parseInt(message);
								valid = true;
							}
							catch (NumberFormatException e) {
								sendMessage("ERROR - That is not a number. Enter Number " + (i+1) + ":", false);
							}
						}
						total = total * number;
					}
				}
				
				sendMessage("The Answer is " + total, true);
				
				// Continue or stop - keep asking until the answer is 1 or 2
				sendMessage("Choose 1 to continue or 2 to stop:", false);
				message = (String) in.readObject();
				while (!message.equals("1") && !message.equals("2")) {
					sendMessage("ERROR - Please enter only 1 or 2. Choose 1 to continue or 2 to stop:", false);
					message = (String) in.readObject();
				}
			}
			while(!message.equals("2"));
			
			sendMessage("Goodbye " + clientName, true);
		}
		catch(IOException | ClassNotFoundException classnot)
		{
			System.out.println("There's an error!");
		}
	
		//4: Closing connection
		try
		{
			in.close();
			out.close();
			socket.close();
		}
		catch(IOException ioException)
		{
			ioException.printStackTrace();
		}
	}

	void sendMessage(String msg, Boolean printout)
	{
	try{
		out.writeObject(msg);
		out.flush();
	      if (printout) {
	            System.out.println(clientName + " > " + msg); // print with client name
	            }
	}
	catch(IOException ioException){
		ioException.printStackTrace();
	}
	}

}