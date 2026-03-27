package com.doritech.api.DigiApp.Common;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.doritech.api.DigiApp.Service.ParamService;

@Service
public class General {

	private static Map<String, Integer> referenceMap = new HashMap<>();
	private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");

	@Autowired
	ParamService paramService;

	public String checkNull(String s) {
		if (s == null)
			return "";
		else
			return s;
	}

	public int checkZero(int s) {
		if (s == 0)
			return 0;
		else
			return s;
	}

	public String checkStatus(String s) {

		if (s.equals("A")) {
			return "Activated";
		} else if (s.equals("D")) {
			return "Deactivated";
		} else {
			return s;
		}

	}

	public Timestamp getCurrentTimeStamp() {
		return new Timestamp(System.currentTimeMillis());
	}

	public Date getCurrentDate() {
		Long millis = System.currentTimeMillis();
		return new Date(millis);
	}

//	 public String getCellValue(Cell nextCell) {
//
//	      String cellType = nextCell.getCellTypeEnum().toString();
//	      System.out.println("cellType:="+cellType);
//	      int ci = nextCell.getColumnIndex();
//	      String pattern = "####";
//	      DecimalFormat decimalFormat = new DecimalFormat(pattern);
//	      switch (cellType) {
//	      
//	      case "NUMERIC":
//	         return nextCell.getStringCellValue();
//	      case "STRING":
//	         return "" + nextCell.getStringCellValue() == "null" ? "" : nextCell.getStringCellValue();
//	      case "BLANK":
//	         return ""; 
//	      default:
//	         return "";
//	      }
//	   }
//	 
//	 public byte[] base64toByte(String base64String) throws Exception {
//			byte[] bytes = null;
//			try {
////				bytes = Base64.getDecoder().decode(base64String);
//				bytes = DatatypeConverter.parseBase64Binary(base64String.split(",")[0]);
//			} catch (Exception e) {
//				e.printStackTrace();
//			}
//			return bytes;
//		} 

	public static Date parseSqlDate(String dateStr) throws Exception {
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		java.util.Date utilDate = formatter.parse(dateStr);
		return new java.sql.Date(utilDate.getTime());
	}

	public static Timestamp parseSqlTimestamp(String dateTimeStr) throws Exception {
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		java.util.Date utilDate = formatter.parse(dateTimeStr);
		return new java.sql.Timestamp(utilDate.getTime());
	}

	public boolean checkHyphen(String itemCode) {
		if (itemCode != null && itemCode.contains("-") && !itemCode.contains(" ")) {
			return true;
		} else {
			return false;
		}
	}

	public String generateIndent() {
	    int number = paramService.getIndent();
	    System.out.println(number);
	    
	    String currentDate = new java.text.SimpleDateFormat("ddMMyyyy").format(new java.util.Date());
	    String currentTime = new java.text.SimpleDateFormat("HHmmss").format(new java.util.Date());
	    
	    if (!referenceMap.containsKey(currentDate)) {
	        referenceMap.put(currentDate, number);
	    } else {
	        referenceMap.put(currentDate, referenceMap.get(currentDate) + number);
	    }

	    int orderNumber = referenceMap.get(currentDate);
	    String formattedOrderNumber = String.format("%06d", orderNumber);
	    
	    String ticketNumber =  currentDate + currentTime + formattedOrderNumber;
	    System.out.println("ticketNumber-->>" + ticketNumber);
	    
	    return ticketNumber;
	}


}
