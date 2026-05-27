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
import org.jkiss.code.Nullable;
import org.jkiss.dbeaver.DBDatabaseException;
import org.jkiss.dbeaver.DBException;
import org.jkiss.dbeaver.Log;
import org.jkiss.dbeaver.ext.generic.model.*;
import org.jkiss.dbeaver.ext.generic.model.meta.GenericMetaModel;
import org.jkiss.dbeaver.ext.generic.model.meta.GenericMetaObject;
import org.jkiss.dbeaver.ext.xugu.XuguConstants;
import org.jkiss.dbeaver.model.DBPDataSourceContainer;
import org.jkiss.dbeaver.model.DBUtils;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCPreparedStatement;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCResultSet;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCSession;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCStatement;
import org.jkiss.dbeaver.model.impl.jdbc.JDBCUtils;
import org.jkiss.dbeaver.model.impl.jdbc.cache.JDBCBasicDataTypeCache;
import org.jkiss.dbeaver.model.impl.jdbc.struct.JDBCDataType;
import org.jkiss.dbeaver.model.runtime.DBRProgressMonitor;
import org.jkiss.dbeaver.model.struct.DBSEntityConstraintType;
import org.jkiss.dbeaver.model.struct.rdb.DBSProcedureType;
import org.jkiss.utils.CommonUtils;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Xugu meta model
 */
public class XuguMetaModel extends GenericMetaModel {

    private static final Log log = Log.getLog(XuguMetaModel.class);

    public XuguMetaModel() {
        super();
    }

    @NotNull
    @Override
    public GenericDataSource createDataSourceImpl(@NotNull DBRProgressMonitor monitor, @NotNull DBPDataSourceContainer container) throws DBException {
        return new XuguDataSource(monitor, container, this);
    }

    @Override
    public JDBCBasicDataTypeCache<GenericStructContainer, ? extends JDBCDataType> createDataTypeCache(@NotNull GenericStructContainer container) {
        return new XuguDataTypeCache(container);
    }

    @Override
    public XuguSchema createSchemaImpl(@NotNull GenericDataSource dataSource, GenericCatalog catalog, @NotNull String schemaName) throws DBException {
        return new XuguSchema(dataSource, schemaName, true);
    }

    @Override
    public GenericTableBase createTableOrViewImpl(GenericStructContainer container, String tableName, String tableType, JDBCResultSet dbResult) {
        if (tableType != null && isView(tableType)) {
            return new GenericView(container, tableName, tableType, dbResult);
        }
        return new XuguTable(container, tableName, tableType, dbResult);
    }

    @Override
    public boolean supportsSequences(@NotNull GenericDataSource dataSource) {
        return true;
    }

    @Override
    public JDBCStatement prepareSequencesLoadStatement(@NotNull JDBCSession session, @NotNull GenericStructContainer container) throws SQLException {
        JDBCPreparedStatement dbStat = session.prepareStatement(
            "SELECT SEQUENCE_NAME, INCREMENT_BY, MIN_VALUE, MAX_VALUE, LAST_NUMBER, CACHE_SIZE, CYCLE_FLAG, ORDER_FLAG " +
            "FROM ALL_SEQUENCES WHERE SEQUENCE_OWNER = ?");
        dbStat.setString(1, container.getName());
        return dbStat;
    }

    @Override
    public GenericSequence createSequenceImpl(
        @NotNull JDBCSession session,
        @NotNull GenericStructContainer container,
        @NotNull JDBCResultSet dbResult
    ) {
        String name = JDBCUtils.safeGetString(dbResult, "SEQUENCE_NAME");
        if (CommonUtils.isEmpty(name)) {
            return null;
        }
        long lastValue = JDBCUtils.safeGetLong(dbResult, "LAST_NUMBER");
        long incrementBy = JDBCUtils.safeGetLong(dbResult, "INCREMENT_BY");
        long minValue = JDBCUtils.safeGetLong(dbResult, "MIN_VALUE");
        long maxValue = JDBCUtils.safeGetLong(dbResult, "MAX_VALUE");
        return new XuguSequence(container, name, null, lastValue, minValue, maxValue, incrementBy, dbResult);
    }

    @Override
    public boolean supportsTriggers(@NotNull GenericDataSource dataSource) {
        return true;
    }

    @NotNull
    @Override
    public JDBCStatement prepareTableTriggersLoadStatement(
        @NotNull JDBCSession session,
        @NotNull GenericStructContainer container,
        GenericTableBase table
    ) throws SQLException {
        JDBCPreparedStatement dbStat = session.prepareStatement(
            "SELECT TRIGGER_NAME FROM ALL_TRIGGERS WHERE OWNER = ? AND TABLE_NAME = ?");
        dbStat.setString(1, container.getName());
        dbStat.setString(2, table.getName());
        return dbStat;
    }

    @NotNull
    @Override
    public GenericTrigger createTableTriggerImpl(@NotNull JDBCSession session, @NotNull GenericStructContainer genericStructContainer, @NotNull
    GenericTableBase genericTableBase, String triggerName, @NotNull JDBCResultSet resultSet) throws DBException {
        if (CommonUtils.isEmpty(triggerName)) {
            triggerName = JDBCUtils.safeGetString(resultSet, "TRIGGER_NAME");
        }
        return new GenericTableTrigger(genericTableBase, triggerName, null);
    }

    @Override
    public XuguTableColumn createTableColumnImpl(
        @NotNull DBRProgressMonitor monitor,
        JDBCResultSet dbResult,
        @NotNull GenericTableBase table,
        String columnName,
        String typeName,
        int valueType,
        int sourceType,
        int ordinalPos,
        long columnSize,
        long charLength,
        Integer scale,
        Integer precision,
        int radix,
        boolean notNull,
        String remarks,
        String defaultValue,
        boolean autoIncrement,
        boolean autoGenerated
    ) {
        return new XuguTableColumn(table, columnName, typeName, valueType, sourceType, ordinalPos, columnSize,
                charLength, scale, precision, radix, notNull, remarks, defaultValue, autoIncrement, autoGenerated);
    }

    @Override
    public JDBCStatement prepareUniqueConstraintsLoadStatement(@NotNull JDBCSession session, @NotNull GenericStructContainer owner, @Nullable GenericTableBase forParent) throws SQLException, DBException {
        JDBCPreparedStatement dbStat = session.prepareStatement(
            "SELECT\n" +
            "    uc.CONSTRAINT_NAME,\n" +
            "    uc.CONSTRAINT_TYPE,\n" +
            "    uc.TABLE_NAME,\n" +
            "    LISTAGG(ucc.COLUMN_NAME, ',') WITHIN GROUP (ORDER BY ucc.POSITION) AS COLUMN_LIST\n" +
            "FROM\n" +
            "    ALL_CONSTRAINTS uc\n" +
            "    JOIN ALL_CONS_COLUMNS ucc ON uc.CONSTRAINT_NAME = ucc.CONSTRAINT_NAME AND uc.OWNER = ucc.OWNER\n" +
            "WHERE\n" +
            "    uc.OWNER = ?\n" +
            "    AND uc.TABLE_NAME = ?\n" +
            "    AND uc.CONSTRAINT_TYPE IN ('P', 'U')\n" +
            "GROUP BY\n" +
            "    uc.CONSTRAINT_NAME, uc.CONSTRAINT_TYPE, uc.TABLE_NAME");
        dbStat.setString(1, owner.getName());
        dbStat.setString(2, forParent.getName());
        return dbStat;
    }

    @Override
    public DBSEntityConstraintType getUniqueConstraintType(@NotNull JDBCResultSet dbResult) throws DBException, SQLException {
        String type = dbResult.getString("CONSTRAINT_TYPE");
        if ("P".equals(type)) {
            return DBSEntityConstraintType.PRIMARY_KEY;
        } else if ("U".equals(type)) {
            return DBSEntityConstraintType.UNIQUE_KEY;
        }
        return DBSEntityConstraintType.UNIQUE_KEY;
    }

    @Override
    public boolean supportsUniqueKeys() {
        return true;
    }

    @NotNull
    @Override
    public GenericUniqueKey createConstraintImpl(@NotNull GenericTableBase table, String constraintName, DBSEntityConstraintType constraintType, JDBCResultSet dbResult, boolean persisted) {
        return new GenericUniqueKey(table, constraintName, constraintType, dbResult, persisted);
    }

    @Nullable
    @Override
    public GenericTableConstraintColumn[] createConstraintColumnsImpl(@NotNull JDBCSession session, @NotNull GenericTableBase parent, @NotNull
    GenericUniqueKey object, GenericMetaObject pkObject, JDBCResultSet dbResult) throws DBException {
        String columnListStr = JDBCUtils.safeGetString(dbResult, "COLUMN_LIST");
        List<String> columnNameList = CommonUtils.splitString(columnListStr, ',');
        List<GenericTableConstraintColumn> columns = new ArrayList<>(columnNameList.size());
        for (String columnName : columnNameList) {
            GenericTableColumn column = parent.getAttribute(session.getProgressMonitor(), columnName);
            if (column == null) {
                throw new DBException("Column '" + columnName + "' not found in table " + parent.getName());
            }
            columns.add(new GenericTableConstraintColumn(object, column, 0));
        }
        return columns.toArray(new GenericTableConstraintColumn[0]);
    }

    @Override
    public void loadProcedures(@NotNull DBRProgressMonitor monitor, @NotNull GenericObjectContainer container) throws DBException {
        GenericDataSource dataSource = container.getDataSource();
        try (JDBCSession session = DBUtils.openMetaSession(monitor, container, "Read Xugu procedures")) {
            try (JDBCPreparedStatement dbStat = session.prepareStatement(
                    "SELECT OBJECT_NAME, OBJECT_TYPE FROM ALL_OBJECTS " +
                    "WHERE OWNER = ? AND OBJECT_TYPE IN ('PROCEDURE', 'FUNCTION') " +
                    "ORDER BY OBJECT_NAME")) {
                dbStat.setString(1, container.getName());
                try (JDBCResultSet dbResult = dbStat.executeQuery()) {
                    while (dbResult.nextRow()) {
                        String name = JDBCUtils.safeGetString(dbResult, "OBJECT_NAME");
                        String type = JDBCUtils.safeGetString(dbResult, "OBJECT_TYPE");
                        DBSProcedureType routineType = "FUNCTION".equals(type) ?
                            DBSProcedureType.FUNCTION : DBSProcedureType.PROCEDURE;
                        final GenericProcedure procedure = createProcedureImpl(
                                container,
                                name,
                                name,
                                null,
                                routineType,
                                null);
                        container.addProcedure(procedure);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DBDatabaseException(e, dataSource);
        }
    }

    @Override
    public String getAutoIncrementClause(GenericTableColumn column) {
        return "GENERATED ALWAYS AS IDENTITY";
    }

    @Override
    public boolean isTableCommentEditable() {
        return true;
    }

    @Override
    public boolean isTableColumnCommentEditable() {
        return true;
    }

    @Override
    public boolean isColumnNotNullByDefault() {
        return true;
    }
}
