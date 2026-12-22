package com.gratex.bl.reports.sql.utils

import groovy.transform.CompileStatic
import org.apache.poi.ss.usermodel.CellStyle
import org.apache.poi.xssf.streaming.SXSSFCell

import java.sql.ResultSet
import java.util.function.Function

@CompileStatic
class FormattedColl<A, B> {

    final String nm;
    final String format;

    FormattedColl(String nm, String format) {
        this(nm, false,null, format)
    }

    FormattedColl(String nm, Function<A, B> fn) {
        this(nm, false, fn, null)
    }

    FormattedColl(String nm, boolean isRs, Function<A, B> fn) {
        this(nm, isRs, fn, null)
    }

    FormattedColl(Function<A, B> fn, String format) {
        this(null, false, fn, format)
    }

    FormattedColl(boolean isRs, Function<A, B> fn, String format) {
        this(null, isRs, fn, format)
    }

    FormattedColl(Function<A, B> fn) {
        this(null, false, fn, null)
    }

    FormattedColl(boolean isRs, Function<A, B> fn) {
        this(null, isRs, fn, null)
    }

    FormattedColl(String nm, Function<A, B> fn, String format) {
        this(nm, false, fn, format)
    }

    FormattedColl(String nm, boolean isRs, Function<A, B> fn, String format) {
        this.nm = nm
        this.format = format
        this.fn = fn
        this.isRs = isRs
    }

    CellStyle st = null

    def format(SXSSFCell c){
        if(format == null){
            return
        }

        if(st == null) {
            def wb = c.getSheet().getWorkbook()

            st = wb.createCellStyle()
            st.setDataFormat(wb.createDataFormat().getFormat(format))
        }
        c.setCellStyle(st)
    }

    @Override
    String toString() { return nm }

    final Function<?, ?> fn;
    final boolean isRs;

    Object value(Object o, ResultSet rs) {
        if(fn != null){
            if(isRs){
                return ((Function<Object, Object>)fn).apply(rs)
            }else {
                return ((Function<Object, Object>)fn).apply(o)
            }
        }
        return o
    }
}
