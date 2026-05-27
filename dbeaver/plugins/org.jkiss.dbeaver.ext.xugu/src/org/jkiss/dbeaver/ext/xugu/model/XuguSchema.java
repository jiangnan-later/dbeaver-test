/*
 * DBeaver - Universal Database Manager
 * Copyright (C) 2010-2026 DBeaver Corp and others
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jkiss.dbeaver.ext.xugu.model;

import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ext.generic.model.GenericDataSource;
import org.jkiss.dbeaver.ext.generic.model.GenericSchema;
import org.jkiss.dbeaver.ext.generic.model.GenericStructContainer;
import org.jkiss.dbeaver.model.meta.Property;

/**
 * Xugu schema
 */
public class XuguSchema extends GenericSchema {

    public XuguSchema(GenericDataSource dataSource, String schemaName, boolean persisted) {
        super(dataSource, schemaName, persisted);
    }

    @NotNull
    @Override
    @Property(viewable = true, order = 1)
    public String getName() {
        return super.getName();
    }

    @Override
    public boolean isSystem() {
        String name = getName();
        return "SYS".equalsIgnoreCase(name) ||
               "SYSTEM".equalsIgnoreCase(name) ||
               "SYSDBA".equalsIgnoreCase(name) ||
               "PUBLIC".equalsIgnoreCase(name);
    }
}
