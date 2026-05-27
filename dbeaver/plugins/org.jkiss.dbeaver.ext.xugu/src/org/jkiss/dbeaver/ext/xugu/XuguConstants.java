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
package org.jkiss.dbeaver.ext.xugu;

import org.jkiss.dbeaver.model.struct.DBSObjectType;

/**
 * Xugu constants
 */
public class XuguConstants {

    public static final String DRIVER_CLASS_NAME = "com.xugu.cloudjdbc.Driver";
    public static final String DEFAULT_PORT = "5138";
    public static final String DEFAULT_DATABASE = "SYSTEMDB";
    public static final String DEFAULT_USER = "SYSDBA";

    public static final String NAME = "NAME";
    public static final String TYPE$ = "TYPE$";
    public static final String SUBTYPE$ = "SUBTYPE$";

    public enum ObjectType implements DBSObjectType {
        TABLE("Table"),
        VIEW("View"),
        INDEX("Index"),
        CONSTRAINT("Constraint"),
        TRIGGER("Trigger"),
        PROCEDURE("Procedure"),
        FUNCTION("Function"),
        SEQUENCE("Sequence"),
        SYNONYM("Synonym"),
        SCHEMA("Schema"),
        TABLESPACE("Tablespace"),
        USER("User"),
        ROLE("Role"),
        PACKAGE("Package"),
        TYPE("Type");

        private final String title;

        ObjectType(String title) {
            this.title = title;
        }

        @Override
        public String getTypeName() {
            return title;
        }

        @Override
        public String getDescription() {
            return title;
        }
    }
}
