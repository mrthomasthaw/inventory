package com.mrthaw.inventory_backend.common.entity_listener;


import com.mrthaw.inventory_backend.common.entity.AuditingRevisionEntity;
import com.mrthaw.inventory_backend.common.util.TraceHelperUtils;
import org.hibernate.envers.RevisionListener;

import java.util.Arrays;

public class AuditingRevisionEntityListener implements RevisionListener {


    @Override
    public void newRevision(Object revisionEntity) {
        AuditingRevisionEntity revision = (AuditingRevisionEntity) revisionEntity;

        revision.setUpdatedBy("Unknown");

        String stackTrace = TraceHelperUtils.getTracesInString(Arrays.asList(Thread.currentThread().getStackTrace()));

        revision.setTrace(stackTrace);
    }
}