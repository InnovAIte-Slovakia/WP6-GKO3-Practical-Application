package com.gratex.bl.reports.sql.utils

import com.gratex.bl.httpreport.definition.SqlXlsxHttpReport
import com.gratex.bl.repository.SqlReadRepository
import org.springframework.beans.factory.annotation.Autowired

import javax.sql.DataSource
import java.sql.Connection

abstract class GkoXlsxHttpReport extends SqlXlsxHttpReport{

    SqlReadRepository reportRepository() {
        return null
    }

    @Autowired
    DataSource dataSource

    public Connection reportRepositoryConnection(){
        dataSource.getConnection()
    }

}
