package com.gratex.bl.reports.sql.utils

import com.gratex.bl.httpreport.definition.SqlXlsxHttpReport
import com.gratex.bl.util.SqlQueryUtils
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.apache.poi.ss.usermodel.CellStyle
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.streaming.SXSSFCell
import org.apache.poi.xssf.streaming.SXSSFRow
import org.apache.poi.xssf.streaming.SXSSFSheet
import org.bson.types.Binary
import java.time.LocalDateTime
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.sql.ResultSet
import java.time.ZoneId
import java.time.ZoneOffset

@CompileStatic
class XlsxUtils {

    static final Logger logger = LoggerFactory.getLogger(XlsxUtils.class)

    static void param(String nm, Map data, Closure<?> c){
        def v = data.get(nm)
        if(v) c.call(v)
    }

    static int parameters(SXSSFSheet s, int row, Map reportParameters, Map parameterValues){
        parameters(s, row, reportParameters, parameterValues, 0)
    }

    static int parameters(SXSSFSheet s, int row, Map reportParameters, Map parameterValues,  int merge){
        for(p in parameterValues.entrySet()) if(p.getValue() != null){
            def d = (Map)reportParameters.get(p.getKey())
            if(d) {
                row = parameter(s, row, d.get('name').toString(), p.getValue().toString(), merge)
            }else{
                row = parameter(s, row, p.getKey().toString(), p.getValue().toString(), merge)
            }
        }
        row
    }

    static int title(SXSSFSheet s, int row, String nm){
        def sd = s.getWorkbook().createCellStyle()
        def f = s.getWorkbook().createFont()
        f.setFontHeightInPoints((short)14)
        sd.setFont(f)

        def r = s.createRow(row)
        def c = r.createCell(0)
        c.setCellStyle(sd)
        c.setCellValue(nm)
        row += 2
        row
    }

    static int parameter(SXSSFSheet s, int row, String nm, Object value){
        parameter(s, row, nm, value, 0)
    }

    static int parameter(SXSSFSheet s, int row, String nm, Object value, int merge){
        if(value != null){
            def r = s.createRow(row)
            r.createCell(0).setCellValue(nm)

            if(value instanceof Collection){
                def c = (Collection)value
                int i = 1
                for(v in c){
                    r.createCell(i).setCellValue(v.toString())
                    i ++
                }
            }else {
                def x = r.createCell(1)
                if (merge > 0) {
                    r.getSheet().addMergedRegion(new CellRangeAddress(row, row, 1, 1 + merge))
                }
                x.setCellValue(value.toString())
            }
            row ++
        }
        row
    }

    static Pair<Integer, Integer> writeSqlParams(SqlXlsxHttpReport.Context repo, SXSSFSheet s, int row, String nm, String sql, List<?> params){
        def q = sql
        for(p in params){
            q = q.replaceFirst('\\?', " '"+p+"' ")
        }
        writeSql(repo, s, row, nm, q, [], new ReMap(repo, null, null))
    }

    static Pair<Integer, Integer> writeSql(SqlXlsxHttpReport.Context repo, SXSSFSheet s, int row, String nm, String sql, List<?> params){
        writeSql(repo, s, row, nm, sql, params, new ReMap(repo, null, null))
    }

    static Pair<Integer, Integer> writeSql(SqlXlsxHttpReport.Context repo, SXSSFSheet s, int row, String nm, String sql, List<?> params, Map nmRemap){
        writeSql(repo, s, row, nm, sql, params, new ReMap(repo, nmRemap))
    }

    static Pair<Integer, Integer> writeSql(SqlXlsxHttpReport.Context repo, SXSSFSheet s, int row, String nm, String sql, List<?> params, ReMap remap){
        def conn = repo.connection()
        try (def ps = conn.prepareStatement(sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i))
            }

            long start = System.currentTimeMillis()
            try (def rs = ps.executeQuery()) {
                def r = writeSql(s, row, nm, rs, remap)

                long elapsed = System.currentTimeMillis()- start

                if(elapsed > 10 * 1000){
                    logger.warn("Query time: $elapsed , rows read: ${r.left()} , for query: "+sql)
                }else{
                    logger.info("Query time: $elapsed , rows read: ${r.left()} , for query: "+sql)
                }

                return r
            }
        }
    }

    static Pair<Integer, Integer> writeSql(SXSSFSheet s, int row, String nm, ResultSet rs, ReMap remap){

        if(nm != null) {
            row += 2
            s.createRow(row).createCell(0).setCellValue(nm)
        }

        def wb = s.getWorkbook()

        def bold = wb.createCellStyle()
        bold.setAlignment(HorizontalAlignment.CENTER)
        def f = wb.createFont()
        f.setBold(true)
        bold.setFont(f)
        remap.customizeheader(bold, f)

        def sdInt = wb.createCellStyle()
        sdInt.setDataFormat( wb.createDataFormat().getFormat('0') )

        def sdNum = wb.createCellStyle()
        sdNum.setDataFormat( wb.createDataFormat().getFormat('#,##0.00') )

        def sd = wb.createCellStyle()
        sd.setDataFormat( wb.createDataFormat().getFormat('yyyy-MM-dd') )

        def st = wb.createCellStyle()
        st.setDataFormat( wb.createDataFormat().getFormat('yyyy-MM-dd h:mm:ss') )

        def formats = new HashMap<Integer, FormattedColl>()

//        repo.collection().session{ Connection conn ->
//            try(def ps = conn.prepareStatement(sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)){
//                for(int i = 0; i < params.size(); i++){
//                    ps.setObject(i+1, params.get(i))
//                }
//                try(def rs = ps.executeQuery()){

        def mtdt = rs.getMetaData()
        def cnt = mtdt.getColumnCount()

        if(remap.header()) row ++
        SXSSFRow h = remap.header() ? s.createRow(row) : null

        def inds = new ArrayList<Integer>()
        for(int i = 0; i < cnt; i++){
            String cnm = mtdt.getColumnName(i + 1)
            if(!cnm.startsWith('_')){

                def nv = remap.format(cnm)
                if(nv){
                    if(nv instanceof FormattedColl){
                        formats.put(inds.size(), (FormattedColl)nv)
                    }
                    cnm = nv.toString()
                }

                cnm = remap.localize(cnm)

                if(h != null) {
                    def cl = h.createCell(inds.size())
                    cl.setCellStyle(bold)
                    cl.setCellValue(cnm)
                }
                inds.add(i)
            }
        }

        remap.accept(h)

        def coolsCount = inds.size()

        while (remap.test(rs)){
            row += 1 + remap.accept(row, s, true, new SetValue() {
                @Override
                SXSSFCell setValue(SXSSFRow rx, int i, Object val) {
                    def cz = rx.createCell(i)
                    def cf = formats.get(i)
                    cellValue(cz, val, sd, st, sdNum, sdInt)
                    if(cf) cf.format(cz)
                    cz
                }
            })

            def r = s.createRow(row)
            for(int i = 0; i < inds.size(); i++){
                def cz = r.createCell(i)
                def cf = formats.get(i)
                def val = rs.getObject(inds[i]+1)
                if(val instanceof String){
                    String sVal = (String)val
                    val = sVal.trim()
                }

                if(cf) val = cf.value(val, rs)
                cellValue(cz, val, sd, st, sdNum, sdInt)
                if(cf) cf.format(cz)
            }

            remap.accept(rs, r)
            row += remap.accept(row, s, false, new SetValue() {
                @Override
                SXSSFCell setValue(SXSSFRow rx, int i, Object val) {
                    def cz = rx.createCell(i)
                    def cf = formats.get(i)
                    cellValue(cz, val, sd, st, sdNum, sdInt)
                    if(cf) cf.format(cz)
                    cz
                }
            })
        }

        row += remap.accept(row, s, null, new SetValue() {
            @Override
            SXSSFCell setValue(SXSSFRow rx, int i, Object val) {
                def cz = rx.createCell(i)
                def cf = formats.get(i)
                cellValue(cz, val, sd, st, sdNum, sdInt)
                if(cf) cf.format(cz)
                cz
            }
        })

//                }
//            }
//        }

        new Pair<>(row, coolsCount)
    }

    static def cellValue(SXSSFCell c, Object v, CellStyle date, CellStyle dateTime, CellStyle sdNum, CellStyle sdInt){
        if(v instanceof Number){
            if(v instanceof Integer || v instanceof Long || v instanceof Short || v instanceof Byte || v instanceof BigInteger){
                c.setCellStyle(sdInt)
            }else{
                c.setCellStyle(sdNum)
            }
            c.setCellValue(((Number)v).doubleValue())
        }else if(v instanceof Boolean){
            c.setCellValue((Boolean)v)
        }else if(v instanceof String){
            c.setCellValue((String)v)
        }else if(v instanceof Date){
            if(v instanceof java.sql.Date){
                c.setCellValue((Date)v)
                c.setCellStyle(date)
            }else{
                c.setCellValue((Date) v)
                c.setCellStyle(dateTime)
            }
        }else if(v != null){
            if(v.getClass().isArray()){
                def a = (Object[])v
                if(a.length > 0){
                    if(Byte.class == a[0].getClass()){
                        def bin = new Binary((byte[])v)
                        c.setCellValue( SqlQueryUtils.binaryLiteral(bin) )
                    }else{
                        c.setCellValue( a.join(", ") )
                    }
                }
            }else{
                c.setCellValue(v.toString())
            }
        }
    }

}
