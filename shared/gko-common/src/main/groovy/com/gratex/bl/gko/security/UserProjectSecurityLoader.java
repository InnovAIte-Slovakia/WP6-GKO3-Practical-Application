// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.gko.security;

import com.gratex.bl.interfaces.cache.AutoEnumCacheProvider;
import com.gratex.bl.interfaces.cache.EnumCachePartialProvider;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.mongodb.client.model.Filters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
public class UserProjectSecurityLoader implements EnumCachePartialProvider<UserProjectSecurity>, AutoEnumCacheProvider<UserProjectSecurity> {

    @Autowired @Lazy
    EntityRepository projectRepository;

    @Autowired @Lazy
    EntityRepository projectMemberRepository;


    @Override
    public UserProjectSecurity load(Object entityId) {

        Set<String> memberProjects = new HashSet<>();
        Map<String, Set<String>> roleProjects = new HashMap<>();

        projectMemberRepository.find( Filters.eq("user", entityId)).cache(false).securityFilter(false).forEach (row-> {
            String project = row.string("project");
            memberProjects.add(project);
            for (String role : UserProjectSecurity.ROLES) {
                if (Boolean.TRUE.equals(row.bool(role)))
                    roleProjects.computeIfAbsent(role, k -> new HashSet<>()).add(project);
            }
        });

//        if(!memberProjects.isEmpty()) {
//            projectRepository.find(
//                    Filters.in("path.parentId", memberProjects)).securityFilter(false).cache(false).forEach(row -> {
//                memberProjects.add(row.string("code"));
//            });
//        }

        if(!memberProjects.isEmpty()) {
            projectRepository.find(
                            Filters.elemMatch("path", Filters.in("parentId", memberProjects)))
                    .securityFilter(false).cache(false).forEach(row -> {
                        memberProjects.add(row.string("code"));
                    });
        }

        return new UserProjectSecurity(memberProjects, roleProjects);
    }

    @Override
    public Map<Object, UserProjectSecurity> load(Set<Object> codes) {
        Map<Object, UserProjectSecurity> result = new HashMap<>();
        for (Object code : codes) {
            result.put(code, load(code));
        }
        return result;
    }

    @Override
    public String getName() {
        return UserProjectSecurity.class.getSimpleName();
    }

    @Override
    public String getTag(UserProjectSecurity entity) {
        return entity.tag();
    }
}
