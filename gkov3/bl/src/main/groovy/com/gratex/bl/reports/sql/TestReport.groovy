package com.gratex.bl.reports.sql


import com.gratex.bl.reports.sql.utils.GkoXlsxHttpReport
import com.gratex.bl.reports.sql.utils.XlsxUtils
import com.gratex.bl.repository.type.LocalizedString
import org.apache.poi.xssf.streaming.SXSSFWorkbook
import org.springframework.stereotype.Component

@Component
class TestReport extends GkoXlsxHttpReport{

    @Override
    void process(Map parameterValues, OutputStream outputStream, Context context) {
        try (def wb = new SXSSFWorkbook()) {
            def s = wb.createSheet('S1')
            s.trackAllColumnsForAutoSizing()

            def sql = """
                select 1 as a
                """.toString().trim()

            def cc = XlsxUtils.writeSql(context, s, 1, null, sql, [], [:]).right()

            for (int j = 0; j < cc; j++) s.autoSizeColumn(j)
            wb.write(outputStream)
        }
    }

    @Override
    LocalizedString name() {
        return new LocalizedString([en:'TestReport'])
    }

    @Override
    Map<String, Map> reportParameters() {
        [
            parameter: [ name: 'num', uiComponent: "text", type: 'string', required: true ]
        ]
    }

    @Override
    String filename(Map parameterValues) {
        return "report.xlsx"
    }
}
