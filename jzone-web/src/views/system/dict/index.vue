<template>
    <div>
        <el-card>
            <template #header>
                <div class="card-header">
                    <span>字典管理</span>
                    <el-button
                        v-auth="['sys:dict:create']"
                        type="primary"
                        icon="Plus"
                        @click="openAddType"
                        >新增字典类型</el-button
                    >
                </div>
            </template>

            <el-row :gutter="16">
                <el-col :xs="24" :lg="10">
                    <el-form
                        inline
                        :model="typeQuery"
                        @submit.prevent="loadTypes"
                    >
                        <el-form-item label="字典名称">
                            <el-input
                                v-model="typeQuery.dictName"
                                placeholder="字典名称"
                                clearable
                            />
                        </el-form-item>
                        <el-form-item label="状态">
                            <el-select
                                v-model="typeQuery.status"
                                placeholder="全部"
                                clearable
                                style="width: 100px"
                            >
                                <el-option label="正常" :value="1" />
                                <el-option label="禁用" :value="0" />
                            </el-select>
                        </el-form-item>
                        <el-form-item>
                            <el-button
                                type="primary"
                                icon="Search"
                                @click="loadTypes"
                                >查询</el-button
                            >
                            <el-button icon="Refresh" @click="resetTypeQuery"
                                >重置</el-button
                            >
                        </el-form-item>
                    </el-form>

                    <el-table
                        :data="typeList"
                        v-loading="typeLoading"
                        border
                        stripe
                        highlight-current-row
                        @current-change="handleTypeSelect"
                    >
                        <el-table-column
                            prop="dictName"
                            label="字典名称"
                            min-width="120"
                        />
                        <el-table-column
                            prop="dictType"
                            label="字典类型"
                            min-width="150"
                            show-overflow-tooltip
                        />
                        <el-table-column prop="status" label="状态" width="80">
                            <template #default="{ row }">
                                <el-tag
                                    :type="
                                        row.status === 1 ? 'success' : 'danger'
                                    "
                                    >{{
                                        row.status === 1 ? "正常" : "禁用"
                                    }}</el-tag
                                >
                            </template>
                        </el-table-column>
                        <el-table-column label="操作" width="160" fixed="right">
                            <template #default="{ row }">
                                <el-button
                                    v-auth="['sys:dict:update']"
                                    link
                                    type="primary"
                                    icon="Edit"
                                    @click.stop="openEditType(row)"
                                    >编辑</el-button
                                >
                                <el-button
                                    v-auth="['sys:dict:delete']"
                                    link
                                    type="danger"
                                    icon="Delete"
                                    @click.stop="handleDeleteType(row)"
                                    >删除</el-button
                                >
                            </template>
                        </el-table-column>
                    </el-table>

                    <el-pagination
                        v-model:current-page="typeQuery.pageIndex"
                        v-model:page-size="typeQuery.pageSize"
                        :total="typeTotal"
                        :page-sizes="[10, 20, 50]"
                        layout="total, prev, pager, next"
                        style="margin-top: 12px; justify-content: flex-end"
                        @change="loadTypes"
                    />
                </el-col>

                <el-col :xs="24" :lg="14">
                    <div class="item-header">
                        <span>
                            字典数据
                            <el-tag v-if="currentType" type="info">{{
                                currentType.dictType
                            }}</el-tag>
                        </span>
                        <div class="item-actions">
                            <el-button
                                :loading="refreshLoading"
                                :disabled="!currentType"
                                icon="Refresh"
                                @click="handleRefresh"
                                >刷新缓存</el-button
                            >
                            <el-button
                                v-auth="['sys:dict:create']"
                                type="primary"
                                icon="Plus"
                                :disabled="!currentType"
                                @click="openAddItem"
                                >新增字典数据</el-button
                            >
                        </div>
                    </div>

                    <el-table
                        :data="itemList"
                        v-loading="itemLoading"
                        border
                        stripe
                    >
                        <el-table-column
                            prop="itemLabel"
                            label="字典标签"
                            min-width="120"
                        />
                        <el-table-column
                            prop="itemValue"
                            label="字典键值"
                            min-width="110"
                        />
                        <el-table-column prop="sort" label="排序" width="70" />
                        <el-table-column prop="status" label="状态" width="80">
                            <template #default="{ row }">
                                <el-tag
                                    :type="
                                        row.status === 1 ? 'success' : 'danger'
                                    "
                                    >{{
                                        row.status === 1 ? "正常" : "禁用"
                                    }}</el-tag
                                >
                            </template>
                        </el-table-column>
                        <el-table-column
                            prop="remark"
                            label="备注"
                            min-width="140"
                            show-overflow-tooltip
                        />
                        <el-table-column label="操作" width="160" fixed="right">
                            <template #default="{ row }">
                                <el-button
                                    v-auth="['sys:dict:update']"
                                    link
                                    type="primary"
                                    icon="Edit"
                                    @click="openEditItem(row)"
                                    >编辑</el-button
                                >
                                <el-button
                                    v-auth="['sys:dict:delete']"
                                    link
                                    type="danger"
                                    icon="Delete"
                                    @click="handleDeleteItem(row)"
                                    >删除</el-button
                                >
                            </template>
                        </el-table-column>
                    </el-table>
                </el-col>
            </el-row>
        </el-card>

        <el-dialog
            v-model="typeDialogVisible"
            :title="typeDialogTitle"
            width="500px"
            @close="resetTypeForm"
        >
            <el-form
                ref="typeFormRef"
                :model="typeForm"
                :rules="typeRules"
                label-width="90px"
            >
                <el-form-item label="字典名称" prop="dictName">
                    <el-input v-model="typeForm.dictName" />
                </el-form-item>
                <el-form-item label="字典类型" prop="dictType">
                    <el-input
                        v-model="typeForm.dictType"
                        :disabled="!!typeForm.id"
                    />
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-radio-group v-model="typeForm.status">
                        <el-radio :value="1">正常</el-radio>
                        <el-radio :value="0">禁用</el-radio>
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="备注">
                    <el-input v-model="typeForm.remark" type="textarea" />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="typeDialogVisible = false">取消</el-button>
                <el-button
                    type="primary"
                    :loading="typeSubmitLoading"
                    @click="handleTypeSubmit"
                    >确定</el-button
                >
            </template>
        </el-dialog>

        <el-dialog
            v-model="itemDialogVisible"
            :title="itemDialogTitle"
            width="520px"
            @close="resetItemForm"
        >
            <el-form
                ref="itemFormRef"
                :model="itemForm"
                :rules="itemRules"
                label-width="90px"
            >
                <el-form-item label="字典标签" prop="itemLabel">
                    <el-input v-model="itemForm.itemLabel" />
                </el-form-item>
                <el-form-item label="字典键值" prop="itemValue">
                    <el-input v-model="itemForm.itemValue" />
                </el-form-item>
                <el-form-item label="排序" prop="sort">
                    <el-input-number
                        v-model="itemForm.sort"
                        :min="0"
                        controls-position="right"
                    />
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-radio-group v-model="itemForm.status">
                        <el-radio :value="1">正常</el-radio>
                        <el-radio :value="0">禁用</el-radio>
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="备注">
                    <el-input v-model="itemForm.remark" type="textarea" />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="itemDialogVisible = false">取消</el-button>
                <el-button
                    type="primary"
                    :loading="itemSubmitLoading"
                    @click="handleItemSubmit"
                    >确定</el-button
                >
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
defineOptions({ name: "SystemDict" });
import { ref, reactive, onMounted, nextTick } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
    pageDictType,
    addDictType,
    editDictType,
    deleteDictType,
    listDictItems,
    addDictItem,
    editDictItem,
    deleteDictItem,
    refreshDictCache,
} from "@/api/system/dict";

const typeLoading = ref(false);
const typeSubmitLoading = ref(false);
const typeList = ref([]);
const typeTotal = ref(0);
const typeQuery = reactive({
    pageIndex: 1,
    pageSize: 10,
    dictName: "",
    dictType: "",
    status: null,
});
const currentType = ref(null);

const itemLoading = ref(false);
const itemSubmitLoading = ref(false);
const refreshLoading = ref(false);
const itemList = ref([]);

const typeDialogVisible = ref(false);
const typeDialogTitle = ref("");
const typeFormRef = ref();
const typeForm = reactive({
    id: null,
    dictName: "",
    dictType: "",
    status: 1,
    remark: "",
});
const typeRules = {
    dictName: [{ required: true, message: "请输入字典名称", trigger: "blur" }],
    dictType: [{ required: true, message: "请输入字典类型", trigger: "blur" }],
    status: [{ required: true, message: "请选择状态", trigger: "change" }],
};

const itemDialogVisible = ref(false);
const itemDialogTitle = ref("");
const itemFormRef = ref();
const itemForm = reactive({
    id: null,
    dictType: "",
    itemLabel: "",
    itemValue: "",
    sort: 0,
    status: 1,
    remark: "",
});
const itemRules = {
    itemLabel: [{ required: true, message: "请输入字典标签", trigger: "blur" }],
    itemValue: [{ required: true, message: "请输入字典键值", trigger: "blur" }],
    sort: [{ required: true, message: "请输入排序", trigger: "change" }],
    status: [{ required: true, message: "请选择状态", trigger: "change" }],
};

async function loadTypes() {
    typeLoading.value = true;
    try {
        const res = await pageDictType(typeQuery);
        typeList.value = res.records || [];
        typeTotal.value = Number(res.total || 0);
        if (!currentType.value && typeList.value.length) {
            await nextTick();
            await handleTypeSelect(typeList.value[0]);
        }
    } finally {
        typeLoading.value = false;
    }
}

function resetTypeQuery() {
    Object.assign(typeQuery, {
        pageIndex: 1,
        dictName: "",
        dictType: "",
        status: null,
    });
    loadTypes();
}

async function handleTypeSelect(row) {
    currentType.value = row;
    itemList.value = [];
    if (!row) return;
    await loadItems(row.dictType);
}

async function loadItems(dictType) {
    itemLoading.value = true;
    try {
        itemList.value = await listDictItems(dictType);
    } finally {
        itemLoading.value = false;
    }
}

function openAddType() {
    typeDialogTitle.value = "新增字典类型";
    Object.assign(typeForm, {
        id: null,
        dictName: "",
        dictType: "",
        status: 1,
        remark: "",
    });
    typeDialogVisible.value = true;
}

function openEditType(row) {
    typeDialogTitle.value = "编辑字典类型";
    Object.assign(typeForm, {
        id: row.id,
        dictName: row.dictName,
        dictType: row.dictType,
        status: row.status,
        remark: row.remark,
    });
    typeDialogVisible.value = true;
}

function resetTypeForm() {
    typeFormRef.value?.resetFields();
}

async function handleTypeSubmit() {
    await typeFormRef.value.validate();
    typeSubmitLoading.value = true;
    try {
        if (typeForm.id) {
            await editDictType(typeForm.id, { ...typeForm });
        } else {
            await addDictType({ ...typeForm });
        }
        ElMessage.success("操作成功");
        typeDialogVisible.value = false;
        currentType.value = null;
        await loadTypes();
    } finally {
        typeSubmitLoading.value = false;
    }
}

async function handleDeleteType(row) {
    await ElMessageBox.confirm(
        `确定删除字典类型 "${row.dictName}" 吗？`,
        "提示",
        { type: "warning" },
    );
    try {
        await deleteDictType(row.id);
        ElMessage.success("删除成功");
        if (currentType.value?.id === row.id) {
            currentType.value = null;
            itemList.value = [];
        }
        await loadTypes();
    } catch {}
}

function openAddItem() {
    itemDialogTitle.value = "新增字典项";
    Object.assign(itemForm, {
        id: null,
        dictType: currentType.value.dictType,
        itemLabel: "",
        itemValue: "",
        sort: 0,
        status: 1,
        remark: "",
    });
    itemDialogVisible.value = true;
}

function openEditItem(row) {
    itemDialogTitle.value = "编辑字典项";
    Object.assign(itemForm, {
        id: row.id,
        dictType: row.dictType,
        itemLabel: row.itemLabel,
        itemValue: row.itemValue,
        sort: row.sort,
        status: row.status,
        remark: row.remark,
    });
    itemDialogVisible.value = true;
}

function resetItemForm() {
    itemFormRef.value?.resetFields();
}

async function handleItemSubmit() {
    await itemFormRef.value.validate();
    itemSubmitLoading.value = true;
    try {
        if (itemForm.id) {
            await editDictItem(itemForm.id, { ...itemForm });
        } else {
            await addDictItem({ ...itemForm });
        }
        ElMessage.success("操作成功");
        itemDialogVisible.value = false;
        await loadItems(currentType.value.dictType);
    } finally {
        itemSubmitLoading.value = false;
    }
}

async function handleDeleteItem(row) {
    await ElMessageBox.confirm(
        `确定删除字典项 "${row.itemLabel}" 吗？`,
        "提示",
        { type: "warning" },
    );
    try {
        await deleteDictItem(row.id);
        ElMessage.success("删除成功");
        await loadItems(currentType.value.dictType);
    } catch {}
}

async function handleRefresh() {
    refreshLoading.value = true;
    try {
        await refreshDictCache(currentType.value.dictType);
        ElMessage.success("缓存刷新成功");
    } finally {
        refreshLoading.value = false;
    }
}

onMounted(loadTypes);
</script>

<style scoped lang="scss">
.card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
}

.item-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 12px;
    font-weight: 600;
}

.item-actions {
    display: flex;
    gap: 8px;
}

@media (max-width: 1200px) {
    .item-header {
        margin-top: 16px;
    }
}
</style>
