package com.gratex.bl.sla.reports

import com.gratex.rqlAntlr.RqlException
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.ResponseBody

@Controller
class SlaReportsController {

    @Autowired
    List<SlaChrModelReport> chrModelReports

    @ResponseBody
    @GetMapping(value = "/report/chr/{type}/{id}")
    def createReport(
            @PathVariable(required=false, name = "type") String type,
            @PathVariable(required=false, name = "id") String id,
            HttpServletResponse res) {

        for(def r : chrModelReports){
            for(def t : r.templates()) {
                if (t.name() == type) {
                    res.setHeader('Content-Type', ' application/vnd.openxmlformats-officedocument.wordprocessingml.document')
                    res.setHeader('Content-Disposition', 'attachment; filename="' + type + '-' + id + '.docx"')

                    r.generate(id, res.getOutputStream(), t)
                    return
                }
            }
        }

        throw new RqlException('not found '+type).httpStatus(400)

    }

}
