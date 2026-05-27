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
import org.jkiss.dbeaver.model.impl.jdbc.JDBCUtils;
import org.jkiss.dbeaver.model.meta.Property;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCResultSet;
import org.jkiss.dbeaver.model.struct.DBSObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Xugu tablespace
 */
public class XuguTablespace implements DBSObject {

    private final GenericDataSource dataSource;
    private final long id;
    private final String name;
    private final List<XuguDataFile> dataFiles = new ArrayList<>();

    public XuguTablespace(GenericDataSource dataSource, JDBCResultSet resultSet) {
        this.dataSource = dataSource;
        this.id = JDBCUtils.safeGetLong(resultSet, "ID");
        this.name = JDBCUtils.safeGetString(resultSet, "NAME");
    }

    @Override
    public DBSObject getParentObject() {
        return dataSource;
    }

    @Override
    public GenericDataSource getDataSource() {
        return dataSource;
    }

    @NotNull
    @Override
    @Property(viewable = true, order = 1)
    public String getName() {
        return name;
    }

    @Property(viewable = true, order = 2)
    public long getId() {
        return id;
    }

    @Override
    public boolean isPersisted() {
        return true;
    }

    @Override
    public String getDescription() {
        return null;
    }

    public void addDataFile(XuguDataFile file) {
        dataFiles.add(file);
    }

    public Collection<XuguDataFile> getDataFiles() {
        return dataFiles;
    }
}
