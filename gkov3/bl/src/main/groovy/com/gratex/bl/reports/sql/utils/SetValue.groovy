package com.gratex.bl.reports.sql.utils

import org.apache.poi.xssf.streaming.SXSSFCell
import org.apache.poi.xssf.streaming.SXSSFRow

public interface SetValue {

    public SXSSFCell setValue(SXSSFRow row, int ind, Object v);

}
