package com.gratex.bl.reports.sql.utils

import com.gratex.bl.httpreport.definition.SqlXlsxHttpReport;
import com.gratex.bl.interfaces.cron.InterruptException;
import com.gratex.bl.util.LocalizationUtils;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;

public class ReMap {

    protected final Collection<String> resourceBundles;
    protected final Map format;

    final SqlXlsxHttpReport.Context context;

    public ReMap(SqlXlsxHttpReport.Context context) {
        this(context, null,  null);
    }

    public ReMap(SqlXlsxHttpReport.Context context, Map format) {
        this(context, null, format);
    }

    public ReMap(SqlXlsxHttpReport.Context context, Collection<String> resourceBundles) {
        this(context, resourceBundles, null);
    }

    public ReMap(SqlXlsxHttpReport.Context context, Collection<String> resourceBundles, Map format) {
        this.resourceBundles = resourceBundles;
        this.format = format;
        this.language = ReportUtil.language();
        this.context = context;
    }

    public Object format(String coll){
        if(format == null) return null;
        return format.get(coll);
    }

    final Locale language;

    public String localize(String s) {
        if (resourceBundles != null){
            String x = LocalizationUtils.translate(resourceBundles, s, language);
            if (x != null) return x;
        }
        return s;
    }

    public void accept(SXSSFRow sr){
    }

    public void accept(ResultSet rs, SXSSFRow sr){
    }

    public int accept(int row, SXSSFSheet s, Boolean before, SetValue v){
        return 0;
    }

    boolean header = true;

    public boolean header(){
        return header;
    }

    public ReMap header(boolean h){
        header = h;
        return this;
    }

    public void customizeheader(CellStyle style, Font font){

    }

//    /** split pages support */
//    public Pair<Integer, Integer> writeSql(SXSSFSheet s, int row, String nm, ResultSet rs){
//        return XlsxUtils.writeSql(s, row, nm, rs, this);
//    }

    /** split pages support */
    public boolean test(ResultSet rs) throws SQLException {
        if(Thread.interrupted()){
            throw new InterruptException();
        }
        boolean has = doNext(rs);
        if(has){
            context.inc();
        }
        return has;
    }

    protected boolean doNext(ResultSet rs)throws SQLException {
        return rs.next();
    }

}
