package util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import lombok.ToString;

@ToString
public class DateUtil {
	public static java.sql.Date convertSQLDate(Date dt) {
		java.sql.Date dt2 = new java.sql.Date(dt.getTime());
		return dt2;
	}

	public static java.sql.Date convertSQLDate(String datestr) {
		if(datestr == null || datestr.isEmpty()) return null;
		
		SimpleDateFormat sdf = new SimpleDateFormat("y-MM-dd");
		Date dt = null;
		java.sql.Date result = null;
		try {
			dt = sdf.parse(datestr);
			result = new java.sql.Date(dt.getTime());
			return result;
		} catch (ParseException e) {
			System.out.println("날짜 형식이 올바르지 않습니다.");
			return null;
		}
	}
}
