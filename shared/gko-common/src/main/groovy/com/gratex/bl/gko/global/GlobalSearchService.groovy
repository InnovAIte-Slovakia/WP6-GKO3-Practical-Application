package com.gratex.bl.gko.global

import com.gratex.rqlAntlr.RqlException
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Service

import javax.sql.DataSource

/**
 * Executes PostgreSQL Full-Text Search against the global_search_v view.
 *
 * The view unions all searchable entities (pm.task, brq.absence, …).
 * Each entity contributes:
 *   - entity_code   – unique business code (e.g. TASK_000035)
 *   - entity_type   – entity namespace (e.g. TSK, ABS)
 *   - entity_name   – human-readable name / label
 *   - search_text   – plain text of all indexed fields (used by ts_headline)
 *   - search_vector – pre-computed tsvector covering all indexed text fields
 *
 * To add a new entity, extend the view SQL in global_search.sql with a UNION ALL block.
 */
@Service
@CompileStatic
class GlobalSearchService {

    private final NamedParameterJdbcTemplate jdbc

    @Autowired
    GlobalSearchService(DataSource dataSource) {
        this.jdbc = new NamedParameterJdbcTemplate(dataSource)
    }

/**
     * Searches all entities by the given query string.
     *
     * Returns per result:
     *   - code      – business code
     *   - classType – type identifier (TSK, ABS, …)
     *   - name      – display name
     *   - headline  – HTML snippet with matched words wrapped in <b>…</b>
     *   - rank      – relevance score (higher = better match)
     *
     * @param query  raw search phrase, e.g. "Na vykazy"
     * @param classTypes filter by entity types (TSK, ABS, CMT)
     * @param limit  page size (max results per request)
     * @param offset  result offset (for pagination: 0, 15, 30, ...)
     */
    List<Map<String, Object>> search(String query, List<String> classTypes = [], int limit = 15, int offset = 0) {
        if (!query?.trim() || query.trim().length() < 3)
            throw new RqlException("Global search query must be at least 3 character long").httpStatus(400).errorCode("rqlRestrictionError")

        String classTypeFilter = classTypes ? 'AND classType IN (:classTypes)' : ''

        String sql = """
            SELECT
                code,
                classType,
                name,
                parentId,
                ts_headline(
                    'simple',
                    search_text,
                    plainto_tsquery('simple', :query),
                    'StartSel=<b>, StopSel=</b>, MaxWords=15, MinWords=5, MaxFragments=2, FragmentDelimiter=" ... "'
                )                                                               AS headline,
                ts_rank(search_vector, plainto_tsquery('simple', :query))       AS rank
            FROM public.global_search_view
            WHERE search_vector @@ plainto_tsquery('simple', :query)
            ${classTypeFilter}
            ORDER BY rank DESC
            LIMIT :limit OFFSET :offset
        """

        Map<String, Object> params = [
            query: query,
            limit: (Integer) limit,
            offset: (Integer) offset
        ] as Map<String, Object>
        if (classTypes) params['classTypes'] = classTypes

        return jdbc.queryForList(sql, params)
    }
}
