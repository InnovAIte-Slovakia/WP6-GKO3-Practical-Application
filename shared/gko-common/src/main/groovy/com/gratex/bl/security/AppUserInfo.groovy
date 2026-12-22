package com.gratex.bl.security

import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.CommentField
import com.gratex.bl.gko.CommentModel
import com.gratex.bl.gko.MigrationInterface
import com.gratex.bl.gko.MigrationSlaInterface
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.Entity
import com.gratex.bl.model.UserInfo
import com.gratex.bl.utils.GkoUtils
import com.gratex.bl.workflow.model.WorkflowInterface
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class AppUserInfo extends Entity implements CommentField {

    @Autowired
    WorkflowInterface workflowInterface

    @Autowired
    UserInfo userInfo

    @Autowired
    Entity entity

    @Autowired
    CommentModel commentModel

    @Autowired
    EntityRepository companyRepository

    @Autowired
    EntityRepository workingHoursRepository

    @Autowired
    MigrationInterface migrationInterface

    @Autowired
    MigrationSlaInterface migrationSlaInterface

    @Override
    def init() {
        from(
                entity.model,
                workflowInterface.model,
                migrationInterface.model,
                migrationSlaInterface.model,
                userInfo.model
                        .include(['code', 'login', 'roles'])
                        .override('login', { prop -> prop.asProperty().minLength(3).resolve() }),
                object([
                        name                   : string().resolve().name('name').description('name').calculated(),
                        firstName              : string().resolve().name('first name').description('first name'),
                        lastName               : string().resolve().name('last name').description('last name'),

                        company                : string().ref(companyRepository),

                        // e-mail address of the user; the notifications are delivered to it. Common to the GKO and
                        // SLA user, so it lives here and not in one of the subclasses.
                        email                  : string()
                                .name('e-mail')
                                .description('E-mail address the user is notified at'),

                        internal               : bool().required()
                ])
        ).json(false)
                .saveRule(function('computeName')
                        .name('Compute Name')
                        .description('Recomputes name as firstName followed by lastName (blank parts skipped) whenever firstName or lastName changes. Migrated from the legacy name split (first word -> firstName, rest -> lastName).'), ctx -> {
                    if (!ctx.isChanged('firstName', 'lastName'))
                        return

                    Map map = (Map) ctx.entityMap
                    String joined = [map.lastName, map.firstName]
                            .collect { it == null ? '' : it.toString().trim() }
                            .findAll { it }
                            .join(' ')
                    map.name = joined ?: null
                })
    }

}
