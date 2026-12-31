package com.drixess.tools;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ServerTime {
	private int hours;
	private int minutes;
	private int seconds;
	private int deciseconds;
	
	private ServerTime(int hours, int minutes,
						int seconds, int deciseconds) {
		this.hours=hours;
		this.minutes=minutes;
		this.seconds=seconds;
		this.deciseconds=deciseconds;
	}
	
	public static ServerTime now() {
		DateTimeFormatter formatter=DateTimeFormatter.ofPattern("HH:mm:ss:S");
		String[] currentTime=LocalTime.now().format(formatter).split(":");
		int hours=Integer.parseInt(currentTime[0]);
		int minutes=Integer.parseInt(currentTime[1]);
		int seconds=Integer.parseInt(currentTime[2]);
		int deciseconds=Integer.parseInt(currentTime[3]);
		return new ServerTime(hours, minutes, seconds, deciseconds);
	}
	
	public static int[] getRelativeTime(int[] timeLimit, ServerTime originTime, ServerTime timeX) {
		int relativeHour=(timeX.hours-originTime.hours);
		int relativeMinute=(timeX.minutes-originTime.minutes);
		int relativeSecond=(timeX.seconds-originTime.seconds);
		int relativeDecisecond=(timeX.deciseconds-originTime.deciseconds);
		//actual time
		if(timeLimit==null) return null;
		if(timeLimit.length!=4) return null;
		int[] arr=new int[4];
		arr[0]=timeLimit[0]-relativeHour;
		arr[1]=timeLimit[1]-relativeMinute;
		arr[2]=timeLimit[2]-relativeSecond;
		arr[3]=timeLimit[3]-relativeDecisecond;
		return arr;
	}
	
	public boolean equals(ServerTime timeX) {
		if((this.hours==timeX.hours) &&
			(this.minutes==timeX.minutes) &&
			(this.seconds==timeX.seconds) &&
			(this.deciseconds==timeX.deciseconds)) return true;
			return false;
	}
	
}
