const GoodsReceivedView = {
    template: `
    <div class="max-w-7xl mx-auto p-6">

        <!-- Header -->
        <header class="flex justify-between items-center mb-6 pb-4 border-b border-gray-200">
            <div>
                <h1 class="text-2xl font-bold text-gray-900">Goods Received Management</h1>
                <p class="text-sm text-gray-500">Inventory System — Master Data</p>
            </div>
            <div class="flex space-x-3">
                <button v-if="!isFormOpen" @click="openCreateForm" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg shadow-sm text-sm font-medium transition flex items-center space-x-1">
                    <span>➕ Create Goods Received</span>
                </button>
                <button v-if="isFormOpen" @click="closeForm" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg shadow-sm text-sm font-medium transition flex items-center space-x-1">
                    <span>← Back to List</span>
                </button>
                <button @click="searchGoodsReceived" class="px-4 py-2 bg-white border border-gray-300 rounded-lg shadow-sm text-sm font-medium text-gray-700 hover:bg-gray-50 transition">
                    🔄 Refresh
                </button>
            </div>
        </header>

        <!-- ================= SEARCH & LIST VIEW ================= -->
        <div v-if="!isFormOpen">
            <!-- Search & Filter Card -->
            <div class="bg-white p-5 rounded-xl shadow-sm border border-gray-200 mb-6">
                <form @submit.prevent="handleSearch" class="grid grid-cols-1 md:grid-cols-6 gap-4 items-end">
                    <div>
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">GR No</label>
                        <input type="text" v-model="searchQuery.goodsReceivedNo" placeholder="Search GR No..."
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none">
                    </div>
                    <div>
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Purchase Order</label>
                        <select v-model.number="searchQuery.purchaseOrderId"
                                class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-indigo-500 outline-none">
                            <option value="">All Purchase Orders</option>
                            <option v-for="po in purchaseOrdersList" :key="po.id" :value="po.id">{{ po.purchaseOrderNo }}</option>
                        </select>
                    </div>
                    <div>
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">From Date</label>
                        <input type="date" v-model="searchQuery.fromDate"
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-indigo-500 outline-none">
                    </div>
                    <div>
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">To Date</label>
                        <input type="date" v-model="searchQuery.toDate"
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-indigo-500 outline-none">
                    </div>
                    <div>
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Status</label>
                        <select v-model.number="searchQuery.formStatus"
                                class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-indigo-500 outline-none">
                            <option value="">All Statuses</option>
                            <option :value="1">Ready To Process</option>
                            <option :value="2">Processing</option>
                            <option :value="3">Complete</option>
                            <option :value="21">Draft</option>
                        </select>
                    </div>
                    <div class="flex space-x-2">
                        <button type="submit" class="flex-1 bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-2 px-3 rounded-lg text-sm transition shadow-sm">
                            Search
                        </button>
                        <button type="button" @click="resetSearch" class="bg-gray-100 hover:bg-gray-200 text-gray-700 font-medium py-2 px-2 rounded-lg text-sm transition">
                            Reset
                        </button>
                    </div>
                </form>
            </div>

            <!-- Goods Received Table Panel with Pagination -->
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden flex flex-col justify-between">
                <div>
                    <div class="p-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                        <h2 class="font-semibold text-gray-800">Goods Received List</h2>
                        <span class="text-xs font-medium px-2.5 py-1 bg-indigo-100 text-indigo-800 rounded-full">
                            Total: {{ totalCount }}
                        </span>
                    </div>

                    <div class="overflow-x-auto">
                        <table class="w-full text-left border-collapse text-sm">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-200 text-gray-500 font-medium">
                                    <th class="p-3 pl-4">No</th>
                                    <th class="p-3">GR No</th>
                                    <th class="p-3">Purchase Order ID</th>
                                    <th class="p-3">Business Location</th>
                                    <th class="p-3">Received Date</th>
                                    <th class="p-3">Remark</th>
                                    <th class="p-3">Status</th>
                                    <th class="p-3">Created At</th>
                                    <th class="p-3 pr-4 text-right">Actions</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-if="goodsReceivedList.length === 0">
                                    <td colspan="9" class="text-center py-12 text-gray-400">
                                        No goods received records found.
                                    </td>
                                </tr>
                                <tr v-for="(gr, index) in goodsReceivedList" :key="gr.id" class="hover:bg-gray-50 transition">
                                    <td class="p-3 pl-4 font-mono text-xs text-gray-500">{{ (currentPage * pageSize) + index + 1 }}</td>
                                    <td class="p-3 font-mono font-medium text-indigo-600">{{ gr.goodsReceivedNo || '-' }}</td>
                                    <td class="p-3 text-gray-900 font-medium">PO ID: {{ gr.referenceFormNo || '-' }}</td>
                                    <td class="p-3 text-gray-700">{{ gr.businessLocation }}</td>
                                    <td class="p-3 text-gray-600">{{ gr.goodsReceivedDate || '-' }}</td>
                                    <td class="p-3 text-gray-600 max-w-xs truncate" :title="gr.remark || ''">{{ gr.remark || '-' }}</td>
                                    <td class="p-3">
                                        <span class="px-2.5 py-1 text-xs font-semibold rounded-full"
                                              :class="{
                                                  'bg-green-100 text-green-800': getStatusCode(gr.formStatus) === 1,
                                                  'bg-blue-100 text-blue-800': getStatusCode(gr.formStatus) === 2,
                                                  'bg-purple-100 text-purple-800': getStatusCode(gr.formStatus) === 3,
                                                  'bg-amber-100 text-amber-800': getStatusCode(gr.formStatus) === 21
                                              }">
                                            {{ getStatusLabel(gr.formStatus) }}
                                        </span>
                                    </td>
                                    <td class="p-3 text-xs text-gray-500">{{ formatDate(gr.createdTime) }}</td>
                                    <td class="p-3 pr-4 text-right">
                                        <button @click="editGoodsReceived(gr)" 
                                                class="text-xs bg-gray-100 hover:bg-indigo-50 text-indigo-600 font-medium px-3 py-1.5 rounded-md transition border border-gray-200">
                                            ✏️ Edit
                                        </button>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>

                <!-- Pagination Bar -->
                <div class="bg-gray-50 px-6 py-3 border-t border-gray-200 flex items-center justify-between text-sm text-gray-600">
                    <div>
                        Showing <span class="font-medium">{{ startItemIndex }}</span> to <span class="font-medium">{{ endItemIndex }}</span> of <span class="font-medium">{{ totalCount }}</span>
                    </div>
                    <div class="flex items-center space-x-2">
                        <button @click="changePage(-1)" :disabled="currentPage === 0"
                                class="px-3 py-1.5 border border-gray-300 rounded-lg bg-white text-gray-700 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed">
                            Previous
                        </button>
                        <span>Page {{ currentPage + 1 }} of {{ totalPages || 1 }}</span>
                        <button @click="changePage(1)" :disabled="(currentPage + 1) >= totalPages"
                                class="px-3 py-1.5 border border-gray-300 rounded-lg bg-white text-gray-700 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed">
                            Next
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ================= DEDICATED CREATE / EDIT FORM VIEW ================= -->
        <div v-if="isFormOpen" class="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
            <div class="flex justify-between items-center mb-6 pb-4 border-b border-gray-200">
                <h2 class="text-xl font-bold text-gray-900">
                    {{ isEditing ? 'Edit Goods Received' + (form.goodsReceivedNo ? ' (' + form.goodsReceivedNo + ')' : '') : 'Create New Goods Received' }}
                </h2>
                <button @click="closeForm" class="text-sm text-gray-500 hover:text-gray-700">✕ Cancel</button>
            </div>

            <form @submit.prevent="submitForm" class="space-y-6">
                <!-- Master Info Grid -->
                <div class="grid grid-cols-1 md:grid-cols-3 gap-6 bg-gray-50 p-4 rounded-xl border border-gray-200">
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Purchase Order *</label>
                        <select v-model="form.purchaseOrderNo"
                                @change="onPurchaseOrderChange"
                                class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition">
                            <option value="">None (Direct Goods Received)</option>
                            <option v-for="po in purchaseOrdersList" :key="po.id" :value="po.purchaseOrderNo">
                                {{ po.purchaseOrderNo }}
                            </option>
                        </select>
                        <p v-if="isLoadingPoItems" class="text-xs text-indigo-600 mt-1">Loading items from Purchase Order...</p>
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Business Location *</label>
                        <select v-model.number="form.businessLocationId"
                                required
                                class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition">
                            <option value="" disabled>Select Business Location</option>
                            <option v-for="loc in businessLocationsList" :key="loc.id" :value="loc.id">
                                {{ getLocationOptionLabel(loc) }}
                            </option>
                        </select>
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Goods Received Date *</label>
                        <input type="date" v-model="form.goodsReceivedDate" required
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition">
                    </div>

                    <div class="md:col-span-3">
                        <label class="block text-sm font-medium text-gray-700 mb-1">Remark</label>
                        <textarea v-model="form.remark"
                                  rows="2"
                                  placeholder="Enter goods received remark..."
                                  class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition resize-y"></textarea>
                    </div>
                </div>

                <!-- Item List Section -->
                <div>
                    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-3 mb-3">
                        <h3 class="text-md font-semibold text-gray-800">Goods Received Items *</h3>

                        <!-- Server-side Search & Press Enter Box -->
                        <div class="relative flex-1 max-w-md" @keydown.esc="closeSearchDropdown">
                            <div class="relative flex items-center">
                                <span class="absolute inset-y-0 left-0 flex items-center pl-3 pointer-events-none text-gray-400">
                                    🔍
                                </span>
                                <input type="text"
                                       v-model="itemSearchTerm"
                                       @input="onItemSearchInput"
                                       @focus="onItemSearchFocus"
                                       @keydown.down.prevent="moveSearchHighlight(1)"
                                       @keydown.up.prevent="moveSearchHighlight(-1)"
                                       @keydown.enter.prevent="handleItemSearchEnter"
                                       placeholder="Search item by code or name & press Enter..."
                                       class="w-full pl-9 pr-16 py-1.5 text-sm border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 outline-none transition bg-white">
                                <span v-if="isSearchingItems" class="absolute right-7 text-xs text-indigo-500 font-medium">
                                    ...
                                </span>
                                <button v-if="itemSearchTerm"
                                        type="button"
                                        @click="clearItemSearch"
                                        class="absolute right-2 text-gray-400 hover:text-gray-600 text-xs px-1.5 py-0.5 rounded"
                                        title="Clear search">
                                    ✕
                                </button>
                            </div>

                            <!-- Autocomplete Dropdown -->
                            <div v-if="showItemDropdown && itemSearchTerm.trim().length > 0"
                                 class="absolute z-30 mt-1 w-full bg-white border border-gray-200 rounded-xl shadow-lg max-h-60 overflow-y-auto">
                                <div v-if="isSearchingItems" class="px-3.5 py-2.5 text-xs text-gray-500">
                                    Searching items...
                                </div>
                                <div v-else-if="searchedItems.length === 0" class="px-3.5 py-2.5 text-xs text-gray-400">
                                    No matching items found.
                                </div>
                                <button v-else
                                        v-for="(item, idx) in searchedItems"
                                        :key="item.id"
                                        type="button"
                                        @mousedown.prevent="addItemFromSearch(item)"
                                        @mouseenter="highlightedIndex = idx"
                                        class="w-full text-left px-3.5 py-2 text-sm flex items-center justify-between transition border-b border-gray-50 last:border-b-0"
                                        :class="idx === highlightedIndex ? 'bg-indigo-50 text-indigo-900' : 'hover:bg-gray-50 text-gray-800'">
                                    <div class="truncate pr-2">
                                        <span class="font-mono text-xs font-semibold text-indigo-600 mr-1.5">{{ item.itemCode }}</span>
                                        <span class="font-medium">{{ item.itemName }}</span>
                                        <span v-if="item.batchItem"
                                              class="ml-1.5 text-[10px] font-semibold px-1.5 py-0.5 rounded bg-amber-100 text-amber-800">
                                            BATCH
                                        </span>
                                    </div>
                                    <span class="text-[11px] font-mono text-gray-500 shrink-0">
                                        {{ item.unit || item.defaultUnit || 'PCS' }}
                                    </span>
                                </button>
                            </div>
                        </div>
                    </div>

                    <div class="border border-gray-200 rounded-xl overflow-hidden">
                        <table class="w-full text-left border-collapse text-sm">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-200 text-gray-500 font-medium">
                                    <th class="p-3 pl-4 w-12">No</th>
                                    <th class="p-3">Item</th>
                                    <th class="p-3 w-32">Unit</th>
                                    <th v-if="hasBatchItems" class="p-3 w-44">Batch</th>
                                    <th class="p-3 w-36">Received Qty</th>
                                    <th class="p-3 w-48">Remark</th>
                                    <th class="p-3 pr-4 w-20 text-right">Action</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-if="form.itemList.length === 0">
                                    <td :colspan="hasBatchItems ? 7 : 6" class="text-center py-8 text-gray-400">
                                        No items added yet. Select a Purchase Order or search above and press Enter.
                                    </td>
                                </tr>
                                <tr v-for="(row, index) in form.itemList"
                                    :key="row._uid || row.id || index"
                                    class="hover:bg-gray-50 transition"
                                    :class="highlightedRowIndex === index ? 'bg-indigo-50/70' : ''">
                                    <td class="p-3 pl-4 font-mono text-xs text-gray-500">{{ index + 1 }}</td>
                                    <td class="p-3">
                                        <div class="font-medium text-gray-900">
                                            <span class="font-mono text-xs text-indigo-600 mr-1.5">{{ getItemDisplayCode(row) }}</span>
                                            <span>{{ getItemDisplayName(row) }}</span>
                                        </div>
                                    </td>
                                    <td class="p-3">
                                        <!-- DISABLED IF PO IS SELECTED -->
                                        <select v-model="row.unit"
                                                :disabled="!!form.purchaseOrderNo"
                                                class="w-full px-2.5 py-1.5 border border-gray-300 rounded-lg bg-white text-sm focus:ring-2 focus:ring-indigo-500 outline-none disabled:bg-gray-100 disabled:text-gray-500 disabled:cursor-not-allowed">
                                            <option value="" disabled>Unit</option>
                                            <option v-for="u in unitOptions" :key="u" :value="u">{{ u }}</option>
                                        </select>
                                    </td>
                                    <td v-if="hasBatchItems" class="p-3">
                                        <template v-if="isRowBatchItem(row)">
                                            <button type="button"
                                                    @click="openBatchModal(index)"
                                                    class="w-full text-left px-2.5 py-1.5 rounded-lg text-xs font-mono border transition flex items-center justify-between"
                                                    :class="row.batchNo
                                                        ? 'bg-indigo-50/60 border-indigo-200 text-indigo-800 hover:bg-indigo-100/70'
                                                        : 'bg-white border-dashed border-gray-300 text-gray-500 hover:border-indigo-400 hover:text-indigo-600'">
                                                <span class="truncate">{{ row.batchNo || 'Select Batch' }}</span>
                                                <span class="ml-1 text-[10px]">▾</span>
                                            </button>
                                            <div v-if="row.expirationDate" class="text-[11px] text-gray-500 mt-0.5 font-mono">
                                                Exp: {{ row.expirationDate }}
                                            </div>
                                        </template>
                                        <span v-else class="text-gray-300 select-none">—</span>
                                    </td>
                                    <td class="p-3">
                                        <input type="number" step="0.01" min="0.01" v-model.number="row.qty" required
                                               class="w-full px-3 py-1.5 border border-gray-300 rounded-lg text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none"
                                               placeholder="1.00">
                                    </td>
                                    <td class="p-3">
                                        <!-- DISABLED IF PO IS SELECTED -->
                                        <textarea v-model="row.remark"
                                                  :disabled="!!form.purchaseOrderNo"
                                                  class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none disabled:bg-gray-100 disabled:text-gray-500 disabled:cursor-not-allowed"
                                                  placeholder="" rows="1">
                                        </textarea>
                                    </td>
                                    <td class="p-3 pr-4 text-right">
                                        <button type="button" @click="removeItemRow(index)" 
                                                class="text-xs bg-red-50 hover:bg-red-100 text-red-600 font-medium px-2.5 py-1.5 rounded-md transition border border-red-200">
                                            🗑️ Remove
                                        </button>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>

                    <!-- Total Qty Summary Box -->
                    <div class="mt-4 flex justify-end">
                        <div class="bg-gray-50 p-4 rounded-xl border border-gray-200 w-72 space-y-2 text-sm">
                            <div class="flex justify-between text-gray-900 font-bold text-base">
                                <span>Total Received Qty:</span>
                                <span class="font-mono text-indigo-600">{{ computedTotalQty.toFixed(2) }}</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- ================= APPROVAL WORKFLOW ================= -->
                <div v-if="approvalRequired" class="space-y-4">
                    <div v-for="(approver, index) in approvers"
                         :key="index"
                         class="bg-gray-50 p-4 rounded-xl border border-gray-200">
                        <div class="flex items-center justify-between mb-3 pb-2 border-b border-gray-200">
                            <h3 class="text-md font-semibold text-gray-800">
                                Approval Workflow — Level {{ index + 1 }}
                            </h3>
                            <span class="text-xs font-medium px-2 py-0.5 rounded-full bg-amber-100 text-amber-800">
                                Pending Approval Selection
                            </span>
                        </div>
                        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <div>
                                <label class="block text-sm font-medium text-gray-700 mb-1">
                                    Approval User {{ index + 1 }} *
                                </label>
                                <select v-model.number="approver.userId"
                                        required
                                        :disabled="!form.showSaveBtn"
                                        class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition disabled:bg-gray-100 disabled:text-gray-500 disabled:cursor-not-allowed">
                                    <option value="" disabled>Select Approval User</option>
                                    <option v-for="perm in getApproversForLevel(index + 1)"
                                            :key="perm.id ?? perm.userId"
                                            :value="perm.userId">
                                        {{ perm.userName }}
                                    </option>
                                </select>
                                <p class="mt-1 text-xs text-gray-500">
                                    Select the authorized user for approval stage {{ index + 1 }}.
                                </p>
                            </div>
                        </div>
                        <div class="mt-3 pt-2.5 border-t border-gray-200/70">
                            <p v-if="approver.approvalStatus === null || approver.approvalStatus === undefined"
                               class="text-xs italic text-gray-400">
                                No approval decision recorded yet for this stage.
                            </p>
                            <p v-else class="text-xs italic text-gray-500">
                                Review status: <span class="font-semibold">{{ approver.approvalStatus }}</span>
                                <span v-if="approver.reviewedTime"> • {{ formatDate(approver.reviewedTime) }}</span>
                            </p>
                        </div>
                    </div>
                </div>

                <!-- Form Actions -->
                <div class="flex items-center space-x-3 pt-4 border-t border-gray-200">
                    <button v-if="form.showSaveBtn" type="submit" 
                            @click="form.formSubmit = false"
                            class="bg-gray-700 hover:bg-gray-800 text-white font-medium py-2.5 px-6 rounded-lg shadow-sm transition">
                        Save As Draft
                    </button>
                    <button v-if="form.showSaveBtn" type="submit" 
                            @click="form.formSubmit = true"
                            class="bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-2.5 px-6 rounded-lg shadow-sm transition">
                        Save
                    </button>
                    <button type="button" @click="closeForm"
                            class="bg-gray-200 hover:bg-gray-300 text-gray-700 font-medium py-2.5 px-6 rounded-lg transition">
                        Cancel
                    </button>
                </div>
            </form>
        </div>

        <!-- ================= BATCH ASSIGNMENT MODAL ================= -->
        <div v-if="batchModal.isOpen"
             class="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4"
             @click.self="closeBatchModal">
            <div class="bg-white rounded-xl shadow-xl border border-gray-200 w-full max-w-md overflow-hidden">
                <div class="px-5 py-4 border-b border-gray-200 flex items-center justify-between bg-gray-50">
                    <div>
                        <h3 class="text-base font-bold text-gray-900">Batch & Expiration Date</h3>
                        <p v-if="batchModal.row" class="text-xs text-gray-500 mt-0.5">
                            {{ getItemDisplayCode(batchModal.row) }} — {{ getItemDisplayName(batchModal.row) }}
                        </p>
                    </div>
                    <button type="button" @click="closeBatchModal" class="text-gray-400 hover:text-gray-600 text-sm">✕</button>
                </div>

                <div class="p-5 space-y-4">
                    <!-- Mode Switcher -->
                    <div class="grid grid-cols-2 gap-2 p-1 bg-gray-100 rounded-lg text-xs font-medium">
                        <button type="button"
                                @click="setBatchModalMode('existing')"
                                class="py-1.5 rounded-md transition"
                                :class="batchModal.mode === 'existing' ? 'bg-white text-indigo-700 shadow-sm font-semibold' : 'text-gray-600 hover:text-gray-900'">
                            Select Existing
                        </button>
                        <button type="button"
                                @click="setBatchModalMode('new')"
                                class="py-1.5 rounded-md transition"
                                :class="batchModal.mode === 'new' ? 'bg-white text-indigo-700 shadow-sm font-semibold' : 'text-gray-600 hover:text-gray-900'">
                            + Add New Batch
                        </button>
                    </div>

                    <!-- Existing Batch Mode -->
                    <div v-if="batchModal.mode === 'existing'" class="space-y-3">
                        <div>
                            <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Selected Batch</label>
                            <div class="flex items-center gap-2">
                                <div class="flex-1 px-3.5 py-2 border border-gray-300 rounded-lg bg-gray-50 text-sm font-mono text-gray-700">
                                    {{ batchModal.selectedBatchNo || 'No batch selected' }}
                                </div>
                                <button type="button"
                                        @click="openBatchListModal"
                                        class="px-3 py-2 bg-indigo-50 text-indigo-600 border border-indigo-200 rounded-lg text-sm font-medium hover:bg-indigo-100 transition">
                                    Browse
                                </button>
                            </div>
                        </div>

                        <div>
                            <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Expiration Date</label>
                            <!-- READ ONLY INPUT -->
                            <input type="date"
                                   v-model="batchModal.expirationDate"
                                   readonly
                                   class="w-full px-3.5 py-2 border border-gray-300 rounded-lg text-sm bg-gray-100 text-gray-500 cursor-not-allowed focus:outline-none">
                        </div>
                    </div>

                    <!-- Add New Batch Mode -->
                    <div v-else class="space-y-3">
                        <div>
                            <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">New Batch Number *</label>
                            <input type="text"
                                   v-model="batchModal.newBatchNo"
                                   placeholder="e.g. BATCH-2026-009"
                                   class="w-full px-3.5 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none">
                        </div>

                        <div>
                            <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Expiration Date *</label>
                            <input type="date"
                                   v-model="batchModal.newExpirationDate"
                                   class="w-full px-3.5 py-2 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-indigo-500 outline-none">
                        </div>
                    </div>
                </div>

                <div class="px-5 py-3.5 bg-gray-50 border-t border-gray-200 flex items-center justify-between">
                    <button type="button"
                            @click="clearBatchOnRow"
                            class="text-xs text-red-600 hover:text-red-700 font-medium px-2.5 py-1.5 rounded-lg hover:bg-red-50 transition">
                        Clear Batch
                    </button>
                    <div class="flex space-x-2">
                        <button type="button"
                                @click="closeBatchModal"
                                class="px-4 py-2 text-xs font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 transition">
                            Cancel
                        </button>
                        <button type="button"
                                @click="applyBatchModal"
                                :disabled="isCreatingBatch"
                                class="px-4 py-2 text-xs font-medium text-white bg-indigo-600 hover:bg-indigo-700 rounded-lg shadow-sm transition disabled:opacity-60 disabled:cursor-not-allowed">
                            {{ batchModal.mode === 'new' ? (isCreatingBatch ? 'Saving...' : 'Save & Assign Batch') : 'Assign Batch' }}
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ================= BATCH LIST MODAL (PAGINATED TABLE) ================= -->
        <div v-if="batchListModal.isOpen"
             class="fixed inset-0 z-[60] flex items-center justify-center bg-black/50 p-4"
             @click.self="batchListModal.isOpen = false">
            <div class="bg-white rounded-xl shadow-2xl border border-gray-200 w-full max-w-2xl overflow-hidden flex flex-col max-h-[85vh]">
                <!-- Header -->
                <div class="px-5 py-4 border-b border-gray-200 flex items-center justify-between bg-gray-50 shrink-0">
                    <div>
                        <h3 class="text-base font-bold text-gray-900">Select Existing Batch</h3>
                        <p class="text-xs text-gray-500 mt-0.5">
                            Item: {{ batchListModal.itemName }} (ID: {{ batchListModal.itemId }})
                        </p>
                    </div>
                    <button type="button" @click="batchListModal.isOpen = false" class="text-gray-400 hover:text-gray-600 text-lg">✕</button>
                </div>

                <!-- Search Bar -->
                <div class="p-4 border-b border-gray-100 bg-white shrink-0">
                    <div class="relative">
                        <span class="absolute inset-y-0 left-0 flex items-center pl-3 pointer-events-none text-gray-400">
                            🔍
                        </span>
                        <input type="text"
                               v-model="batchListModal.searchTerm"
                               @input="onBatchListSearch"
                               placeholder="Search batch by number..."
                               class="w-full pl-9 pr-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none">
                    </div>
                </div>

                <!-- Table -->
                <div class="overflow-y-auto flex-1">
                    <table class="w-full text-left border-collapse text-sm">
                        <thead class="sticky top-0 bg-gray-50 shadow-sm z-10">
                            <tr class="border-b border-gray-200 text-gray-500 font-medium">
                                <th class="p-3 pl-5">Batch No</th>
                                <th class="p-3">Expiry Date</th>
                                <th class="p-3 pr-5 text-right">Action</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100">
                            <tr v-if="batchListModal.isLoading && batchListModal.list.length === 0">
                                <td colspan="3" class="text-center py-8 text-gray-400">
                                    Loading batches...
                                </td>
                            </tr>
                            <tr v-else-if="batchListModal.list.length === 0">
                                <td colspan="3" class="text-center py-8 text-gray-400">
                                    No matching batches found.
                                </td>
                            </tr>
                            <tr v-for="batch in batchListModal.list" :key="batch.id ?? batch.batchNo" class="hover:bg-indigo-50/50 transition">
                                <td class="p-3 pl-5 font-mono text-indigo-700 font-medium">{{ batch.batchNo }}</td>
                                <td class="p-3 text-gray-600">{{ batch.expirationDate || '-' }}</td>
                                <td class="p-3 pr-5 text-right">
                                    <button @click="selectBatchFromList(batch)" 
                                            class="text-xs bg-indigo-600 hover:bg-indigo-700 text-white font-medium px-3 py-1.5 rounded-md transition shadow-sm">
                                        Select
                                    </button>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- Pagination Footer -->
                <div class="bg-gray-50 px-5 py-3 border-t border-gray-200 flex items-center justify-between text-sm text-gray-600 shrink-0">
                    <div>
                        Showing <span class="font-medium">{{ batchListModal.list.length }}</span> of <span class="font-medium">{{ batchListModal.totalCount }}</span>
                    </div>
                    <div class="flex items-center space-x-2">
                        <button @click="changeBatchListPage(-1)" :disabled="batchListModal.currentPage === 0 || batchListModal.isLoading"
                                class="px-3 py-1.5 border border-gray-300 rounded-lg bg-white text-gray-700 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed">
                            Previous
                        </button>
                        <span>Page {{ batchListModal.currentPage + 1 }} of {{ batchListModal.totalPages || 1 }}</span>
                        <button @click="changeBatchListPage(1)" :disabled="(batchListModal.currentPage + 1) >= batchListModal.totalPages || batchListModal.isLoading"
                                class="px-3 py-1.5 border border-gray-300 rounded-lg bg-white text-gray-700 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed">
                            Next
                        </button>
                    </div>
                </div>
            </div>
        </div>

    </div>
    `,
    data() {
        return {
            goodsReceivedList: [],
            purchaseOrdersList: [],
            businessLocationsList: [],
            itemsList: [],
            searchedItems: [],
            itemSearchTerm: '',
            showItemDropdown: false,
            isSearchingItems: false,
            isLoadingPoItems: false,
            highlightedIndex: 0,
            highlightedRowIndex: null,
            itemSearchTimer: null,
            itemSearchSeq: 0,
            poFetchSeq: 0,
            unitOptions: ['PCS', 'BOX', 'SET', 'PKT', 'KG', 'L', 'UNIT'],

            // ── Batch Modal State ──
            batchModal: {
                isOpen: false,
                rowIndex: null,
                row: null,
                mode: 'existing',
                selectedBatchId: null,
                selectedBatchNo: '',
                expirationDate: '',
                newBatchNo: '',
                newExpirationDate: ''
            },
            isCreatingBatch: false,

            // ── Batch List Modal State ──
            batchListModal: {
                isOpen: false,
                itemId: null,
                itemName: '',
                list: [],
                currentPage: 0,
                pageSize: 10,
                totalCount: 0,
                totalPages: 1,
                searchTerm: '',
                isLoading: false,
                fetchSeq: 0,
                searchTimer: null
            },

            // ── Approval Workflow State ──
            // NOTE: Change `formType` if your backend uses a different enum value
            // for Goods Received (PurchaseOrderView uses 1).
            formType: 2,
            approvalRequired: false,
            numOfRequiredApprovalUsers: 0,
            approvers: [],
            approverPermissions: [],

            totalCount: 0,
            currentPage: 0,
            pageSize: 10,
            totalPages: 1,
            isFormOpen: false,
            isEditing: false,
            searchQuery: {
                goodsReceivedNo: '',
                purchaseOrderId: '',
                fromDate: '',
                toDate: '',
                formStatus: ''
            },
            form: {
                id: null,
                goodsReceivedNo: '',
                goodsReceivedDate: new Date().toISOString().split('T')[0],
                purchaseOrderNo: '',
                businessLocationId: '',
                remark: '',
                showSaveBtn: true,
                formSubmit: false,
                itemList: []
            },
            backendUrl: 'http://localhost:8081/api/v1/goods-receiveds',
            poUrl: 'http://localhost:8081/api/v1/purchase-orders',
            businessLocationUrl: 'http://localhost:8081/api/v1/business-locations',
            itemUrl: 'http://localhost:8081/api/v1/items',
            batchUrl: 'http://localhost:8081/api/v1/batches',
            approvalSettingsUrl: 'http://localhost:8081/api/v1/approval-settings',
            approverPermissionsUrl: 'http://localhost:8081/api/v1/approver-permissions',
            approvalsUrl: 'http://localhost:8081/api/v1/approvals'
        };
    },
    computed: {
        startItemIndex() {
            return this.totalCount === 0 ? 0 : (this.currentPage * this.pageSize) + 1;
        },
        endItemIndex() {
            return Math.min((this.currentPage + 1) * this.pageSize, this.totalCount);
        },
        computedTotalQty() {
            if (!this.form.itemList) return 0;
            return this.form.itemList.reduce((sum, row) => sum + (Number(row.qty) || 0), 0);
        },
        hasBatchItems() {
            if (!Array.isArray(this.form.itemList)) return false;
            return this.form.itemList.some(row => this.isRowBatchItem(row));
        }
    },
    mounted() {
        this.fetchPurchaseOrders();
        this.fetchBusinessLocations();
        this.fetchItems();
        this.fetchApprovalSettings();
        this.fetchApproverPermissions();
        this.searchGoodsReceived();
    },
    methods: {
        notify(message, type = 'info') {
            if (typeof this.$toast === 'function') {
                this.$toast(message, type);
            } else {
                alert(message);
            }
        },

        getStatusCode(status) {
            if (status === null || status === undefined) return null;
            return typeof status === 'object' ? status.code : status;
        },

        getStatusLabel(status) {
            if (status === null || status === undefined) return 'Unknown';
            if (typeof status === 'object' && status.desc) return status.desc;
            const code = this.getStatusCode(status);
            if (code === 1) return 'Ready To Process';
            if (code === 2) return 'Processing';
            if (code === 3) return 'Complete';
            if (code === 21) return 'Draft';
            return 'Unknown';
        },

        getLocationOptionLabel(loc) {
            if (!loc) return '';
            const name = loc.name || loc.locationName || loc.businessLocationName || loc.code || `Location #${loc.id}`;
            return loc.code && (loc.name || loc.locationName) ? `${loc.code} - ${name}` : name;
        },

        getBusinessLocationName(gr) {
            if (gr.businessLocationName) return gr.businessLocationName;
            if (!gr.businessLocationId) return '-';
            const found = this.businessLocationsList.find(loc => Number(loc.id) === Number(gr.businessLocationId));
            return found ? this.getLocationOptionLabel(found) : `Location ID: ${gr.businessLocationId}`;
        },

        // ──────────────────────────────────────────────────────────────
        //  APPROVAL WORKFLOW
        // ──────────────────────────────────────────────────────────────
        async fetchApprovalSettings() {
            try {
                const url = new URL(this.approvalSettingsUrl);
                url.searchParams.append('formType', String(this.formType));

                const response = await fetch(url.toString(), {
                    method: 'GET',
                    headers: { 'Content-Type': 'application/json' }
                });
                const result = await response.json();

                if (!response.ok) {
                    console.error('Failed to load approval settings:', result.message);
                    return;
                }

                const data = result.data || result;
                this.approvalRequired = Boolean(data.approvalRequired);
                this.numOfRequiredApprovalUsers = Math.max(
                    0,
                    Number(data.numOfRequiredApprovers) || 0
                );

                this.syncApproversArray();
            } catch (error) {
                console.error('Failed to fetch approval settings:', error);
            }
        },

        async fetchApproverPermissions() {
            try {
                const url = new URL(this.approverPermissionsUrl);
                url.searchParams.append('formType', String(this.formType));

                const response = await fetch(url.toString(), {
                    method: 'GET',
                    headers: { 'Content-Type': 'application/json' }
                });
                const result = await response.json();

                if (!response.ok) {
                    console.error('Failed to load approver permissions:', result.message);
                    this.approverPermissions = [];
                    return;
                }

                const list = Array.isArray(result) ? result : (result.data || []);
                this.approverPermissions = Array.isArray(list) ? list : [];
            } catch (error) {
                console.error('Failed to fetch approver permissions:', error);
                this.approverPermissions = [];
            }
        },

        async fetchApprovalsForForm(formId, formType) {
            if (!formId || !formType) return null;

            try {
                const url = new URL(this.approvalsUrl);
                url.searchParams.append('formId', formId);
                url.searchParams.append('formType', formType);

                const response = await fetch(url.toString(), {
                    method: 'GET',
                    headers: { 'Content-Type': 'application/json' }
                });
                const result = await response.json();

                if (!response.ok) {
                    console.error('Failed to load approvals:', result.message);
                    return null;
                }

                return result.data || null;
            } catch (error) {
                console.error('Failed to fetch approvals:', error);
                return null;
            }
        },

        getApproversForLevel(level) {
            return this.approverPermissions.filter(perm => Number(perm.level) === Number(level));
        },

        syncApproversArray() {
            const needed = this.numOfRequiredApprovalUsers;
            const next = [];
            for (let i = 0; i < needed; i++) {
                next.push(this.approvers[i] || {
                    userId: '',
                    approvalStatus: null,
                    reviewedTime: null
                });
            }
            this.approvers = next;
        },

        buildApprovalUserIdAndLevelPayload() {
            if (!this.approvalRequired) return {};

            return this.approvers.reduce((acc, approver, index) => {
                const userId = Number(approver.userId);
                const level = index + 1;

                if (Number.isInteger(userId) && userId > 0) {
                    acc[String(userId)] = level;
                }
                return acc;
            }, {});
        },

        // ──────────────────────────────────────────────────────────────
        //  EXISTING METHODS
        // ──────────────────────────────────────────────────────────────
        async fetchBusinessLocations() {
            try {
                const response = await fetch(`${this.businessLocationUrl}/search`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ page: 0, pageSize: 100 })
                });
                const result = await response.json();
                if (response.ok || result.code === 91) {
                    if (Array.isArray(result.data)) {
                        this.businessLocationsList = result.data;
                    } else if (result.data && Array.isArray(result.data.list)) {
                        this.businessLocationsList = result.data.list;
                    } else if (Array.isArray(result.list)) {
                        this.businessLocationsList = result.list;
                    } else {
                        this.businessLocationsList = [];
                    }
                }
            } catch (error) {
                console.error('Failed to fetch business locations:', error);
            }
        },

        async fetchPurchaseOrders() {
            try {
                let statusList = this.isEditing ? [1, 2, 3] : [1, 2];
                const response = await fetch(`${this.poUrl}/search`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ formStatus: statusList, page: 0, pageSize: 100 })
                });
                const result = await response.json();
                if (response.ok) {
                    this.purchaseOrdersList = result.data.list || [];
                }
            } catch (error) {
                console.error('Failed to fetch purchase orders list:', error);
            }
        },

        async onPurchaseOrderChange() {
            const purchaseOrderNo = this.form.purchaseOrderNo;
            if (!purchaseOrderNo) {
                this.form.itemList = [];
                return;
            }

            const seq = ++this.poFetchSeq;
            this.isLoadingPoItems = true;
            try {
                const response = await fetch(`${this.poUrl}/code/${encodeURIComponent(purchaseOrderNo)}`, {
                    method: 'GET',
                    headers: { 'Content-Type': 'application/json' }
                });
                const result = await response.json();
                if (seq !== this.poFetchSeq) return;

                if (response.ok) {
                    const poData = result.data || result;
                    if (!this.form.businessLocationId && poData.businessLocationId) {
                        this.form.businessLocationId = Number(poData.businessLocationId);
                    }
                    const rawItems = Array.isArray(poData.itemList)
                        ? poData.itemList
                        : (Array.isArray(poData.items) ? poData.items : []);

                    this.form.itemList = rawItems.map(item => this.buildRowFromPoItem(item));
                } else {
                    this.notify(result.message || 'Failed to load items for selected Purchase Order', 'error');
                }
            } catch (error) {
                if (seq !== this.poFetchSeq) return;
                console.error('Failed to fetch Purchase Order items by code:', error);
                this.notify('Error loading items from Purchase Order', 'error');
            } finally {
                if (seq === this.poFetchSeq) {
                    this.isLoadingPoItems = false;
                }
            }
        },

        buildRowFromPoItem(poItem) {
            const catalog = this.findCatalogItem(poItem.itemId || poItem.id);
            const itemId = Number(poItem.itemId || (catalog ? catalog.id : 0));
            const defaultUnit = poItem.unit || poItem.defaultUnit || (catalog ? (catalog.unit || catalog.defaultUnit) : '') || 'PCS';
            if (defaultUnit && !this.unitOptions.includes(defaultUnit)) {
                this.unitOptions.push(defaultUnit);
            }

            const batchItem = typeof poItem.batchItem === 'boolean'
                ? poItem.batchItem
                : Boolean(poItem.batchNo || (catalog && catalog.batchItem));

            const batchId = poItem.batchId ?? null;
            const batchNo = poItem.batchNo || '';
            const expirationDate = poItem.expirationDate || poItem.expiryDate || '';

            const qty = poItem.remainingQty ?? poItem.qty ?? poItem.orderedQty ?? 1;

            return {
                _uid: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
                id: null,
                itemId,
                itemCode: poItem.itemCode || (catalog ? catalog.itemCode : ''),
                itemName: poItem.itemName || (catalog ? catalog.itemName : ''),
                unit: defaultUnit,
                batchItem,
                batchId,
                batchNo,
                expirationDate,
                qty: Number(qty) || 1,
                remark: poItem.remark || ''
            };
        },

        async fetchItems() {
            try {
                const response = await fetch(`${this.itemUrl}`);
                const result = await response.json();
                if (response.ok || result.code === 91) {
                    this.itemsList = result.data || [];
                }
            } catch (error) {
                console.error('Failed to fetch items list:', error);
            }
        },

        async fetchItemsFromServer(keyword) {
            const seq = ++this.itemSearchSeq;
            this.isSearchingItems = true;
            try {
                const response = await fetch(`${this.itemUrl}/search`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        keyword: keyword,
                        query: keyword,
                        search: keyword,
                        page: 0,
                        pageSize: 20
                    })
                });
                const result = await response.json();
                if (seq !== this.itemSearchSeq) return;

                let list = [];
                if (Array.isArray(result.data)) {
                    list = result.data;
                } else if (result.data && Array.isArray(result.data.list)) {
                    list = result.data.list;
                } else if (Array.isArray(result.list)) {
                    list = result.list;
                }

                if (list.length === 0 && this.itemsList.length > 0) {
                    const q = keyword.toLowerCase();
                    list = this.itemsList.filter(i =>
                        (i.itemCode && i.itemCode.toLowerCase().includes(q)) ||
                        (i.itemName && i.itemName.toLowerCase().includes(q))
                    );
                }

                this.searchedItems = list;
                this.highlightedIndex = 0;
            } catch (error) {
                if (seq !== this.itemSearchSeq) return;
                const q = keyword.toLowerCase();
                this.searchedItems = (this.itemsList || []).filter(i =>
                    (i.itemCode && i.itemCode.toLowerCase().includes(q)) ||
                    (i.itemName && i.itemName.toLowerCase().includes(q))
                );
                this.highlightedIndex = 0;
            } finally {
                if (seq === this.itemSearchSeq) {
                    this.isSearchingItems = false;
                }
            }
        },

        onItemSearchInput() {
            const term = this.itemSearchTerm.trim();
            if (this.itemSearchTimer) {
                clearTimeout(this.itemSearchTimer);
            }
            if (!term) {
                this.searchedItems = [];
                this.showItemDropdown = false;
                this.isSearchingItems = false;
                return;
            }
            this.showItemDropdown = true;
            this.itemSearchTimer = setTimeout(() => {
                this.fetchItemsFromServer(term);
            }, 300);
        },

        onItemSearchFocus() {
            if (this.itemSearchTerm.trim().length > 0) {
                this.showItemDropdown = true;
                if (this.searchedItems.length === 0) {
                    this.fetchItemsFromServer(this.itemSearchTerm.trim());
                }
            }
        },

        closeSearchDropdown() {
            this.showItemDropdown = false;
        },

        clearItemSearch() {
            if (this.itemSearchTimer) {
                clearTimeout(this.itemSearchTimer);
            }
            this.itemSearchTerm = '';
            this.searchedItems = [];
            this.showItemDropdown = false;
            this.highlightedIndex = 0;
        },

        moveSearchHighlight(delta) {
            if (!this.showItemDropdown || this.searchedItems.length === 0) return;
            const len = this.searchedItems.length;
            this.highlightedIndex = (this.highlightedIndex + delta + len) % len;
        },

        async handleItemSearchEnter() {
            const term = this.itemSearchTerm.trim();
            if (!term) return;

            if (this.itemSearchTimer) {
                clearTimeout(this.itemSearchTimer);
            }

            if (this.isSearchingItems || this.searchedItems.length === 0) {
                await this.fetchItemsFromServer(term);
            }

            const candidate = this.searchedItems[this.highlightedIndex] || this.searchedItems[0];
            if (candidate) {
                this.addItemFromSearch(candidate);
            } else {
                this.notify(`No item found matching "${term}"`, 'error');
            }
        },

        findCatalogItem(itemId) {
            const idNum = Number(itemId);
            return (
                this.searchedItems.find(i => Number(i.id) === idNum) ||
                this.itemsList.find(i => Number(i.id) === idNum) ||
                null
            );
        },

        getItemDisplayCode(row) {
            if (row.itemCode) return row.itemCode;
            const found = this.findCatalogItem(row.itemId);
            return found ? found.itemCode : `ID-${row.itemId}`;
        },

        getItemDisplayName(row) {
            if (row.itemName) return row.itemName;
            const found = this.findCatalogItem(row.itemId);
            return found ? found.itemName : 'Unknown Item';
        },

        isRowBatchItem(row) {
            if (!row) return false;
            if (typeof row.batchItem === 'boolean') return row.batchItem;
            if (row.batchId || row.batchNo) return true;
            const found = this.findCatalogItem(row.itemId);
            if (found) {
                return Boolean(found.batchItem);
            }
            return false;
        },

        addItemFromSearch(item) {
            if (!item || !item.id) return;

            const existingIndex = this.form.itemList.findIndex(r => Number(r.itemId) === Number(item.id));
            if (existingIndex !== -1) {
                const existingRow = this.form.itemList[existingIndex];
                existingRow.qty = (Number(existingRow.qty) || 0) + 1;
                this.highlightRow(existingIndex);
                this.clearItemSearch();
                return;
            }

            const defaultUnit = item.unit || item.defaultUnit || 'PCS';
            if (defaultUnit && !this.unitOptions.includes(defaultUnit)) {
                this.unitOptions.push(defaultUnit);
            }

            const newRow = {
                _uid: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
                id: null,
                itemId: Number(item.id),
                itemCode: item.itemCode || '',
                itemName: item.itemName || '',
                unit: defaultUnit,
                batchItem: Boolean(item.batchItem),
                batchId: null,
                batchNo: '',
                expirationDate: '',
                qty: 1,
                remark: item.remark || ''
            };

            this.form.itemList.push(newRow);
            this.highlightRow(this.form.itemList.length - 1);
            this.clearItemSearch();
        },

        highlightRow(index) {
            this.highlightedRowIndex = index;
            setTimeout(() => {
                if (this.highlightedRowIndex === index) {
                    this.highlightedRowIndex = null;
                }
            }, 900);
        },

        // ──────────────────────────────────────────────────────────────
        //  BATCH LOOKUP & ASSIGNMENT MODAL
        // ──────────────────────────────────────────────────────────────
        async fetchBatchById(batchId) {
            if (!batchId) return null;

            try {
                const response = await fetch(`${this.batchUrl}/${encodeURIComponent(batchId)}`, {
                    method: 'GET',
                    headers: { 'Content-Type': 'application/json' }
                });
                const result = await response.json();

                if (!response.ok) {
                    console.error(`Failed to fetch batch ${batchId}:`, result.message);
                    return null;
                }

                return result.data || result;
            } catch (error) {
                console.error(`Error fetching batch ${batchId}:`, error);
                return null;
            }
        },

        async openBatchModal(rowIndex) {
            const row = this.form.itemList[rowIndex];
            if (!row) return;

            this.batchModal = {
                isOpen: true,
                rowIndex: rowIndex,
                row: row,
                mode: 'existing',
                selectedBatchId: row.batchId ?? null,
                selectedBatchNo: row.batchNo || '',
                expirationDate: row.expirationDate || '',
                newBatchNo: '',
                newExpirationDate: ''
            };
        },

        closeBatchModal() {
            this.batchModal.isOpen = false;
            this.batchModal.rowIndex = null;
            this.batchModal.row = null;
        },

        setBatchModalMode(mode) {
            this.batchModal.mode = mode;
        },

        clearBatchOnRow() {
            const row = this.batchModal.row;
            if (row) {
                row.batchId = null;
                row.batchNo = '';
                row.expirationDate = '';
            }
            this.closeBatchModal();
        },

        async applyBatchModal() {
            const row = this.batchModal.row;
            if (!row) return;

            // ── Create a brand-new batch via API ──
            if (this.batchModal.mode === 'new') {
                const newBatchNo = (this.batchModal.newBatchNo || '').trim();
                const newExpDate = this.batchModal.newExpirationDate || '';

                if (!newBatchNo) {
                    this.notify('Please enter a new batch number.', 'error');
                    return;
                }
                if (!newExpDate) {
                    this.notify('Please select an expiration date for the new batch.', 'error');
                    return;
                }

                this.isCreatingBatch = true;
                try {
                    const response = await fetch(this.batchUrl, {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({
                            batchNo: newBatchNo,
                            itemId: parseInt(row.itemId),
                            expiryDate: newExpDate
                        })
                    });

                    const result = await response.json();

                    if (!response.ok) {
                        this.notify('Error: ' + (result.message || 'Failed to create batch'), 'error');
                        return;
                    }

                    const createdBatch = result.data || result;
                    const boundBatchId = createdBatch.id ?? createdBatch.batchId ?? null;
                    const boundBatchNo = createdBatch.batchNo || newBatchNo;
                    const boundExpDate = createdBatch.expiryDate || createdBatch.expirationDate || newExpDate;

                    this.batchModal.selectedBatchId = boundBatchId;
                    this.batchModal.selectedBatchNo = boundBatchNo;
                    this.batchModal.expirationDate = boundExpDate;

                    row.batchId = boundBatchId;
                    row.batchNo = boundBatchNo;
                    row.expirationDate = boundExpDate;

                    this.closeBatchModal();
                    this.notify('Batch created and assigned.', 'success');
                } catch (error) {
                    console.error('Failed to create batch:', error);
                    this.notify('An error occurred while creating the batch.', 'error');
                } finally {
                    this.isCreatingBatch = false;
                }
                return;
            }

            // ── Existing-batch mode: assign locally ──
            if (!this.batchModal.selectedBatchNo) {
                this.notify('Please browse and select a batch number.', 'error');
                return;
            }

            row.batchId = this.batchModal.selectedBatchId ?? null;
            row.batchNo = this.batchModal.selectedBatchNo;
            row.expirationDate = this.batchModal.expirationDate || '';
            this.closeBatchModal();
        },

        // ──────────────────────────────────────────────────────────────
        //  BATCH LIST MODAL (TABLE)
        // ──────────────────────────────────────────────────────────────
        openBatchListModal() {
            const row = this.batchModal.row;
            if (!row) return;

            this.batchListModal.itemId = row.itemId;
            this.batchListModal.itemName = this.getItemDisplayName(row);
            this.batchListModal.searchTerm = '';
            this.batchListModal.currentPage = 0;
            this.batchListModal.list = [];
            this.batchListModal.isOpen = true;

            this.fetchBatchList();
        },

        async fetchBatchList() {
            const modal = this.batchListModal;
            const seq = ++modal.fetchSeq;
            modal.isLoading = true;

            try {
                const payload = {
                    itemId: parseInt(modal.itemId),
                    batchNo: modal.searchTerm || null,
                    page: modal.currentPage,
                    pageSize: modal.pageSize
                };

                const response = await fetch(`${this.batchUrl}/search`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });

                if (seq !== modal.fetchSeq) return;

                const result = await response.json();
                if (response.ok) {
                    const pageData = result.data || {};
                    const list = Array.isArray(pageData.list) ? pageData.list : (Array.isArray(pageData) ? pageData : []);
                    const total = pageData.totalCount ?? pageData.total ?? list.length;

                    modal.list = list.map(b => ({
                        id: b.id ?? b.batchId ?? null,
                        batchNo: b.batchNo,
                        expirationDate: b.expiryDate || b.expirationDate || ''
                    }));
                    modal.totalCount = total;
                    modal.totalPages = Math.ceil(total / modal.pageSize) || 1;
                }
            } catch (error) {
                if (seq !== modal.fetchSeq) return;
                console.error('Failed to fetch batch list:', error);
            } finally {
                if (seq === modal.fetchSeq) {
                    modal.isLoading = false;
                }
            }
        },

        onBatchListSearch() {
            const modal = this.batchListModal;
            if (modal.searchTimer) clearTimeout(modal.searchTimer);

            modal.searchTimer = setTimeout(() => {
                modal.currentPage = 0;
                this.fetchBatchList();
            }, 300);
        },

        changeBatchListPage(direction) {
            const modal = this.batchListModal;
            modal.currentPage += direction;
            this.fetchBatchList();
        },

        selectBatchFromList(batch) {
            this.batchModal.selectedBatchId = batch.id ?? null;
            this.batchModal.selectedBatchNo = batch.batchNo;
            this.batchModal.expirationDate = batch.expirationDate || '';
            this.batchListModal.isOpen = false;
        },

        // ──────────────────────────────────────────────────────────────
        //  GOODS RECEIVED LIST / FORM
        // ──────────────────────────────────────────────────────────────
        async searchGoodsReceived() {
            try {
                const payload = {
                    goodsReceivedNo: this.searchQuery.goodsReceivedNo || null,
                    purchaseOrderId: this.searchQuery.purchaseOrderId !== '' ? parseInt(this.searchQuery.purchaseOrderId) : null,
                    fromDate: this.searchQuery.fromDate || null,
                    toDate: this.searchQuery.toDate || null,
                    formStatus: this.searchQuery.formStatus !== '' ? parseInt(this.searchQuery.formStatus) : null,
                    page: this.currentPage,
                    pageSize: this.pageSize
                };

                const response = await fetch(`${this.backendUrl}/search`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });

                const result = await response.json();
                if (response.ok) {
                    const pageResult = result.data;
                    this.goodsReceivedList = pageResult.list || [];
                    this.totalCount = pageResult.totalCount || 0;
                    this.totalPages = Math.ceil(this.totalCount / this.pageSize) || 1;
                }
            } catch (error) {
                console.error('Failed to search goods received:', error);
            }
        },

        formatDate(dateString) {
            if (!dateString) return '-';
            const date = new Date(dateString);
            return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        },

        handleSearch() {
            this.currentPage = 0;
            this.searchGoodsReceived();
        },

        resetSearch() {
            this.searchQuery = { goodsReceivedNo: '', purchaseOrderId: '', fromDate: '', toDate: '', formStatus: '' };
            this.currentPage = 0;
            this.searchGoodsReceived();
        },

        changePage(direction) {
            this.currentPage += direction;
            this.searchGoodsReceived();
        },

        openCreateForm() {
            this.isEditing = false;
            this.clearItemSearch();

            this.fetchPurchaseOrders();

            const defaultLocationId = this.businessLocationsList.length === 1 ? this.businessLocationsList[0].id : '';
            this.form = {
                id: null,
                goodsReceivedNo: '',
                goodsReceivedDate: new Date().toISOString().split('T')[0],
                purchaseOrderNo: '',
                businessLocationId: defaultLocationId,
                remark: '',
                showSaveBtn: true,
                formSubmit: false,
                itemList: [],
                requestId: crypto.randomUUID()
            };

            // Reset approvers to fresh empty set for this GRN
            this.approvers = Array.from(
                { length: this.numOfRequiredApprovalUsers },
                () => ({ userId: '', approvalStatus: null, reviewedTime: null })
            );

            this.isFormOpen = true;
        },

        normalizeLoadedItem(raw) {
            const catalog = this.findCatalogItem(raw.itemId);
            const unit = raw.unit || raw.defaultUnit || (catalog ? (catalog.unit || catalog.defaultUnit) : '') || 'PCS';
            if (unit && !this.unitOptions.includes(unit)) {
                this.unitOptions.push(unit);
            }
            const batchId = raw.batchId ?? raw.batch?.id ?? null;
            const batchNo = raw.batchNo || raw.batch?.batchNo || '';
            const expirationDate = raw.expirationDate || raw.expiryDate || raw.batch?.expiryDate || raw.batch?.expirationDate || '';
            const batchItem = typeof raw.batchItem === 'boolean'
                ? raw.batchItem
                : Boolean(batchId || batchNo || (catalog && catalog.batchItem));

            return {
                _uid: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
                id: raw.id || null,
                itemId: Number(raw.itemId),
                itemCode: raw.itemCode || (catalog ? catalog.itemCode : ''),
                itemName: raw.itemName || (catalog ? catalog.itemName : ''),
                unit,
                batchItem,
                batchId,
                batchNo,
                expirationDate,
                qty: Number(raw.qty) || 1,
                remark: raw.remark || ''
            };
        },

        async hydrateRowBatchDetails(row) {
            if (!row || !row.batchId) return row;

            const batchData = await this.fetchBatchById(row.batchId);
            if (batchData) {
                row.batchId = batchData.id ?? batchData.batchId ?? row.batchId;
                if (batchData.batchNo) {
                    row.batchNo = batchData.batchNo;
                }
                const resolvedExpDate = batchData.expiryDate || batchData.expirationDate;
                if (resolvedExpDate) {
                    row.expirationDate = resolvedExpDate;
                }
                row.batchItem = true;
            }
            return row;
        },

        async editGoodsReceived(gr) {
            try {
                this.isEditing = true;
                this.clearItemSearch();

                await this.fetchPurchaseOrders();

                const response = await fetch(`${this.backendUrl}/${gr.id}`, {
                    method: 'GET',
                    headers: { 'Content-Type': 'application/json' }
                });
                const result = await response.json();

                if (response.ok) {
                    const data = result.data || result;
                    const normalizedItems = Array.isArray(data.itemList)
                        ? data.itemList.map(row => this.normalizeLoadedItem(row))
                        : [];

                    await Promise.all(
                        normalizedItems
                            .filter(row => row.batchId)
                            .map(row => this.hydrateRowBatchDetails(row))
                    );

                    this.form = {
                        id: data.id,
                        goodsReceivedNo: data.goodsReceivedNo,
                        goodsReceivedDate: data.goodsReceivedDate || new Date().toISOString().split('T')[0],
                        purchaseOrderNo: data.referenceFormNo || '',
                        businessLocationId: data.businessLocationId || '',
                        remark: data.remark || '',
                        showSaveBtn: data.editable,
                        formSubmit: false,
                        itemList: normalizedItems
                    };

                    // 1. Start with empty approvers sized to required count
                    this.approvers = Array.from(
                        { length: this.numOfRequiredApprovalUsers },
                        () => ({ userId: '', approvalStatus: null, reviewedTime: null })
                    );

                    // 2. Load saved approvers only if approval is required
                    if (this.approvalRequired && this.numOfRequiredApprovalUsers > 0) {
                        const approvalData = await this.fetchApprovalsForForm(data.id, this.formType);
                        const reviewList = approvalData?.approvalReviewList || [];

                        reviewList.forEach(review => {
                            const idx = Number(review.level) - 1;
                            if (idx >= 0 && idx < this.approvers.length) {
                                this.approvers[idx] = {
                                    userId: review.approverId != null ? Number(review.approverId) : '',
                                    approvalStatus: review.approvalStatus ?? null,
                                    reviewedTime: review.reviewedTime || null
                                };
                            }
                        });
                    }

                    this.isFormOpen = true;
                } else {
                    this.notify('Error: ' + (result.message || 'Failed to fetch goods received details'), 'error');
                    this.isEditing = false;
                }
            } catch (error) {
                console.error('Failed to fetch goods received details:', error);
                this.notify('An error occurred while loading goods received.', 'error');
                this.isEditing = false;
            }
        },

        closeForm() {
            this.closeBatchModal();
            this.batchListModal.isOpen = false;
            this.clearItemSearch();
            this.isFormOpen = false;
        },

        removeItemRow(index) {
            this.form.itemList.splice(index, 1);
        },

        async submitForm() {
            if (this.form.itemList.length === 0) {
                this.notify('Please add at least one item row.', 'error');
                return;
            }

            for (const row of this.form.itemList) {
                if (this.isRowBatchItem(row) && !row.batchNo) {
                    this.notify(`Please select or add a batch number for ${this.getItemDisplayName(row)}.`, 'error');
                    return;
                }
            }

            if (this.isEditing) {
                await this.updateGoodsReceived();
            } else {
                await this.createGoodsReceived();
            }
        },

        buildItemPayload(item) {
            const payload = {
                itemId: parseInt(item.itemId),
                unit: item.unit || 'PCS',
                qty: Number(item.qty),
                remark: item.remark || '',
                batchId: item.batchId ?? null
            };
            if (item.id) {
                payload.id = item.id;
            }
            if (this.isRowBatchItem(item)) {
                payload.batchNo = item.batchNo || null;
                payload.expirationDate = item.expirationDate || null;
            }
            return payload;
        },

        async createGoodsReceived() {
            try {
                const payload = {
                    goodsReceivedDate: this.form.goodsReceivedDate,
                    purchaseOrderNo: this.form.purchaseOrderNo || null,
                    businessLocationId: this.form.businessLocationId !== '' ? parseInt(this.form.businessLocationId) : null,
                    remark: this.form.remark || '',
                    formSubmit: this.form.formSubmit,
                    approvalUserIdAndLevel: this.buildApprovalUserIdAndLevelPayload(),
                    itemList: this.form.itemList.map(item => this.buildItemPayload(item))
                };

                const headers = { 'Content-Type': 'application/json' };
                if (this.form.requestId) {
                    headers['X-Request-ID'] = this.form.requestId;
                }

                const response = await fetch(this.backendUrl, {
                    method: 'POST',
                    headers,
                    body: JSON.stringify(payload)
                });
                const result = await response.json();
                if (response.ok) {
                    this.notify('Goods Received created successfully!', 'success');
                    this.isFormOpen = false;
                    this.searchGoodsReceived();
                } else {
                    this.notify('Error: ' + (result.message || 'Failed to create goods received'), 'error');
                }
            } catch (error) {
                console.error('Failed to create goods received:', error);
            }
        },

        async updateGoodsReceived() {
            try {
                const payload = {
                    id: this.form.id,
                    goodsReceivedDate: this.form.goodsReceivedDate,
                    purchaseOrderNo: this.form.purchaseOrderNo || null,
                    businessLocationId: this.form.businessLocationId !== '' ? parseInt(this.form.businessLocationId) : null,
                    remark: this.form.remark || '',
                    formSubmit: this.form.formSubmit,
                    approvalUserIdAndLevel: this.buildApprovalUserIdAndLevelPayload(),
                    itemList: this.form.itemList.map(item => this.buildItemPayload(item))
                };

                const response = await fetch(this.backendUrl, {
                    method: 'PATCH',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });
                const result = await response.json();
                if (response.ok) {
                    this.notify('Goods Received updated successfully!', 'success');
                    this.isFormOpen = false;
                    this.searchGoodsReceived();
                } else {
                    this.notify('Error: ' + (result.message || 'Failed to update goods received'), 'error');
                }
            } catch (error) {
                console.error('Failed to update goods received:', error);
            }
        }
    }
};