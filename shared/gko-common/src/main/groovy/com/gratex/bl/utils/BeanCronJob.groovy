package com.gratex.bl.utils

import com.gratex.bl.interfaces.cron.AbstractCronJob
import com.gratex.bl.scope.ExecutionScopeRunnable
import groovy.transform.CompileStatic

@CompileStatic
abstract class BeanCronJob extends AbstractCronJob{

    @Override
    String cronId() {
        def nm = this.getClass().getSimpleName()
        return nm.substring(0, 1).toLowerCase() + nm.substring(1)
    }

    @Override
    void run() {
        new ExecutionScopeRunnable(){
            @Override
            protected void doRun() {
                process()
            }
        }.run()
    }

    abstract void process()

}
