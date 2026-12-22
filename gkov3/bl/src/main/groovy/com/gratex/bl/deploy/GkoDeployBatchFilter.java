// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.deploy;

import com.gratex.bl.batch.DeployBatchFilter;
import com.gratex.bl.interfaces.persistence.RegistryService;
import com.gratex.bl.utils.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class GkoDeployBatchFilter implements DeployBatchFilter {

    @Autowired
    RegistryService registryService;

    @Autowired
    Environment environment;

    public GkoDeployBatchFilter() {}

    @Override
    public boolean test(Pair<String, Resource> pair) {
        if (environment.acceptsProfiles(Profiles.of("local"))) {
            return true;
        }
        return Long.valueOf(1).equals(registryService.getLong("migration"));
    }
}