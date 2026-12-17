package facebook;

import java.time.LocalTime;
import java.time.LocalDate;
import java.io.Serializable;


public class message implements Serializable {
	private static final long serialVersionUID = 1L;
	
	//ID for the msg
	static int num_of_messages = 0;
	
	
	public String text;
	public int sender;
	public int reciver;
	public LocalTime time = LocalTime.now();
	public LocalDate date = LocalDate.now();
	
	public message(String text, int sender, int reciver) {
        this.text = text;
        this.sender = sender;
        this.reciver = reciver;
        num_of_messages +=1;
    }
	
	public int getName() {
		return num_of_messages;
	}

}
