const GoodsIssuedView = {
    template: `
    <div class="max-w-7xl mx-auto p-6">

        <!-- Header -->
        <header class="flex justify-between items-center mb-6 pb-4 border-b border-gray-200">
            <div>
                <h1 class="text-2xl font-bold text-gray-900">Goods Issued Management</h1>
                <p class="text-sm text-gray-500">Inventory System — Master Data</p>
            </div>
            <div class="flex space-x-3">
                <button v-if="!isFormOpen" @click="openCreateForm" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg shadow-sm text-sm font-medium transition flex items-center space-x-1">
                    <span>➕ Create Goods Issued</span>
                </button>
                <button v-if="isFormOpen" @click="closeForm" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg shadow-sm text-sm font-medium transition flex items-center space-x-1">
                    <span>← Back to List</span>
                </button>
                <button @click="searchGoodsIssued" class="px-4 py-2 bg-white border border-gray-300 rounded-lg shadow-sm text-sm font-medium text-gray-700 hover:bg-gray-50 transition">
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
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">GI No</label>
                        <input type="text" v-model="searchQuery.goodsIssuedNo" placeholder="Search GI No..."
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none">
                    </div>

                    <div>
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">SO No</label>
                        <input type="text" v-model="searchQuery.referenceFormNo" placeholder="Search SO No..."
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none">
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

            <!-- Goods Issued Table Panel with Pagination -->
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden flex flex-col justify-between">
                <div>
                    <div class="p-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                        <h2 class="font-semibold text-gray-800">Goods Issued List</h2>
                        <span class="text-xs font-medium px-2.5 py-1 bg-indigo-100 text-indigo-800 rounded-full">
                            Total: {{ totalCount }}
                        </span>
                    </div>

                    <div class="overflow-x-auto">
                        <table class="w-full text-left border-collapse text-sm">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-200 text-gray-500 font-medium">
                                    <th class="p-3 pl-4">No</th>
                                    <th class="p-3">GI No</th>
                                    <th class="p-3">Sale Order No</th>
                                    <th class="p-3">Issued Date</th>
                                    <th class="p-3">Remark</th>
                                    <th class="p-3">Status</th>
                                    <th class="p-3">Created At</th>
                                    <th class="p-3 pr-4 text-right">Actions</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-if="goodsIssuedList.length === 0">
                                    <td colspan="8" class="text-center py-12 text-gray-400">
                                        No goods issued records found.
                                    </td>
                                </tr>
                                <tr v-for="(gi, index) in goodsIssuedList" :key="gi.id" class="hover:bg-gray-50 transition">
                                    <td class="p-3 pl-4 font-mono text-xs text-gray-500">{{ (currentPage * pageSize) + index + 1 }}</td>
                                    <td class="p-3 font-mono font-medium text-indigo-600">{{ gi.goodsIssuedNo || '-' }}</td>
                                    <td class="p-3 text-gray-900 font-medium">{{ gi.referenceFormNo || '-' }}</td>
                                    <td class="p-3 text-gray-600">{{ gi.goodsIssuedDate || '-' }}</td>
                                    <td class="p-3 text-gray-600 max-w-xs truncate" :title="gi.remark || ''">{{ gi.remark || '-' }}</td>
                                    <td class="p-3">
                                        <span class="px-2.5 py-1 text-xs font-semibold rounded-full"
                                              :class="{
                                                  'bg-green-100 text-green-800': getStatusCode(gi.formStatus) === 1,
                                                  'bg-blue-100 text-blue-800': getStatusCode(gi.formStatus) === 2,
                                                  'bg-purple-100 text-purple-800': getStatusCode(gi.formStatus) === 3,
                                                  'bg-amber-100 text-amber-800': getStatusCode(gi.formStatus) === 21 || getStatusCode(gi.formStatus) === 83
                                              }">
                                            {{ getStatusLabel(gi.formStatus) }}
                                        </span>
                                    </td>
                                    <td class="p-3 text-xs text-gray-500">{{ formatDate(gi.createdTime) }}</td>
                                    <td class="p-3 pr-4 text-right">
                                        <button type="button"
                                                @click="editGoodsIssued(gi)"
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
                        <button type="button"
                                @click="changePage(-1)"
                                :disabled="currentPage === 0"
                                class="px-3 py-1.5 border border-gray-300 rounded-lg bg-white text-gray-700 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed">
                            Previous
                        </button>
                        <span>Page {{ currentPage + 1 }} of {{ totalPages || 1 }}</span>
                        <button type="button"
                                @click="changePage(1)"
                                :disabled="(currentPage + 1) >= totalPages"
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
                    {{ isEditing ? 'Edit Goods Issued' + (form.goodsIssuedNo ? ' (' + form.goodsIssuedNo + ')' : '') : 'Create New Goods Issued' }}
                </h2>
                <button type="button" @click="closeForm" class="text-sm text-gray-500 hover:text-gray-700">✕ Cancel</button>
            </div>

            <form @submit.prevent="submitForm" class="space-y-6">
                <!-- Master Info Grid -->
                <div class="grid grid-cols-1 md:grid-cols-3 gap-6 bg-gray-50 p-4 rounded-xl border border-gray-200">
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Sale Order (Optional)</label>
                        <select v-model="form.saleOrderNo"
                                @change="onSaleOrderChange"
                                :disabled="!form.showSaveBtn"
                                class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition disabled:bg-gray-100 disabled:text-gray-500 disabled:cursor-not-allowed">
                            <option value="">None (Direct Goods Issued)</option>
                            <option v-for="so in saleOrderList" :key="so.id ?? so.saleOrderNo" :value="so.saleOrderNo">
                                {{ so.saleOrderNo }}
                            </option>
                        </select>
                        <p v-if="isLoadingSoItems" class="text-xs text-indigo-600 mt-1">Loading items from Sale Order...</p>
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Business Location *</label>
                        <select v-model.number="form.businessLocationId"
                                required
                                :disabled="!form.showSaveBtn"
                                class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition disabled:bg-gray-100 disabled:text-gray-500 disabled:cursor-not-allowed">
                            <option value="" disabled>Select Business Location</option>
                            <option v-for="loc in businessLocationsList" :key="loc.id" :value="loc.id">
                                {{ getLocationOptionLabel(loc) }}
                            </option>
                        </select>
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Goods Issued Date *</label>
                        <input type="date"
                               v-model="form.goodsIssuedDate"
                               required
                               :disabled="!form.showSaveBtn"
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition disabled:bg-gray-100 disabled:text-gray-500">
                    </div>

                    <div class="md:col-span-3">
                        <label class="block text-sm font-medium text-gray-700 mb-1">Remark</label>
                        <textarea v-model="form.remark"
                                  :disabled="!form.showSaveBtn"
                                  rows="2"
                                  placeholder="Enter goods issued remark..."
                                  class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition disabled:bg-gray-100 disabled:text-gray-500"></textarea>
                    </div>
                </div>

                <!-- Item List Section -->
                <div>
                    <!-- Header with Server-Side Item Search Box -->
                    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-3 mb-3">
                        <div class="flex items-center gap-2 shrink-0">
                            <h3 class="text-md font-semibold text-gray-800">Goods Issued Items *</h3>
                            <span class="text-xs font-medium px-2 py-0.5 rounded-full bg-gray-100 text-gray-600">
                                {{ form.itemList.length }} {{ form.itemList.length === 1 ? 'item' : 'items' }}
                            </span>
                        </div>

                        <!-- Item Search & Press Enter Input -->
                        <div v-if="form.showSaveBtn" class="relative flex-1 max-w-lg sm:ml-auto" ref="itemSearchContainer">
                            <span class="absolute inset-y-0 left-0 flex items-center pl-3 pointer-events-none text-gray-400">
                                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
                                </svg>
                            </span>
                            <input type="text"
                                   ref="itemSearchInput"
                                   v-model="itemSearchText"
                                   @focus="onItemSearchFocus"
                                   @input="onItemSearchInput"
                                   @keydown.down.prevent="moveItemHighlight(1)"
                                   @keydown.up.prevent="moveItemHighlight(-1)"
                                   @keydown.enter.prevent="handleItemEnterAdd"
                                   @keydown.esc="showItemDropdown = false"
                                   placeholder="Search item by code or name and press Enter..."
                                   class="w-full pl-9 pr-16 py-2 text-sm bg-white border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 outline-none transition">

                            <div class="absolute inset-y-0 right-0 flex items-center pr-2 gap-1">
                                <button v-if="itemSearchText"
                                        type="button"
                                        @click="clearItemSearch"
                                        class="p-1 text-gray-400 hover:text-gray-600 rounded">
                                    ✕
                                </button>
                                <kbd class="hidden md:inline-block px-1.5 py-0.5 text-[10px] font-semibold text-gray-500 bg-gray-100 border border-gray-200 rounded">
                                    Enter
                                </kbd>
                            </div>

                            <!-- Autocomplete Suggestions Dropdown -->
                            <div v-if="showItemDropdown && itemSearchText.trim().length > 0"
                                 class="absolute left-0 right-0 mt-1.5 bg-white border border-gray-200 rounded-xl shadow-lg z-30 overflow-hidden">
                                <div v-if="isSearchingItems" class="p-3.5 bg-gray-50 text-xs text-gray-500 flex items-center justify-center gap-2">
                                    <svg class="w-4 h-4 animate-spin text-indigo-600" fill="none" viewBox="0 0 24 24">
                                        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                                        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v4a4 4 0 00-4 4H4z"></path>
                                    </svg>
                                    <span>Searching items...</span>
                                </div>
                                <div v-else-if="itemSearchResults.length > 0" class="max-h-60 overflow-y-auto divide-y divide-gray-100">
                                    <button v-for="(item, idx) in itemSearchResults"
                                            :key="item.id"
                                            type="button"
                                            @mousedown.prevent="addCatalogItemToOrder(item)"
                                            @mouseenter="highlightedItemIndex = idx"
                                            :class="idx === highlightedItemIndex ? 'bg-indigo-50' : 'hover:bg-gray-50'"
                                            class="w-full px-3.5 py-2.5 text-left flex items-center justify-between transition">
                                        <div>
                                            <div class="text-sm font-medium text-gray-900">
                                                {{ item.itemName }}
                                                <span v-if="item.batchItem"
                                                      class="ml-1.5 text-[10px] font-semibold px-1.5 py-0.5 rounded bg-amber-100 text-amber-800">
                                                    BATCH
                                                </span>
                                            </div>
                                            <div class="text-xs text-gray-500 font-mono">{{ item.itemCode }}</div>
                                        </div>
                                        <div class="text-right">
                                            <div class="text-xs font-mono font-semibold text-indigo-600">
                                                {{ getCatalogItemPrice(item) ? 'MMK ' + Number(getCatalogItemPrice(item)).toFixed(2) : '' }}
                                            </div>
                                            <div class="text-[11px] text-gray-400">
                                                {{ isItemInList(item.id) ? 'Already in list (+1 qty)' : 'Press Enter to add' }}
                                            </div>
                                        </div>
                                    </button>
                                </div>
                                <div v-else class="p-3 bg-gray-50 text-xs text-gray-500 text-center">
                                    No matching items found for "{{ itemSearchText }}"
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="border border-gray-200 rounded-xl overflow-hidden">
                        <table class="w-full text-left border-collapse text-sm">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-200 text-gray-500 font-medium">
                                    <th class="p-3 pl-4 w-12">No</th>
                                    <th class="p-3">Item</th>
                                    <th v-if="hasBatchItems" class="p-3 w-44">Batch</th>
                                    <th class="p-3 w-36">Price</th>
                                    <th class="p-3 w-40">Issued Quantity</th>
                                    <th class="p-3 w-52">Remark</th>
                                    <th v-if="form.showSaveBtn" class="p-3 pr-4 w-24 text-right">Action</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-if="form.itemList.length === 0">
                                    <td :colspan="hasBatchItems ? (form.showSaveBtn ? 7 : 6) : (form.showSaveBtn ? 6 : 5)" class="text-center py-8 text-gray-400">
                                        No items added yet. Select a Sale Order or search an item above and press Enter.
                                    </td>
                                </tr>
                                <tr v-for="(row, index) in form.itemList"
                                    :key="row._uid || row.id || index"
                                    :class="row.justUpdated ? 'bg-indigo-50/70' : 'hover:bg-gray-50'"
                                    class="transition-colors duration-300">
                                    <td class="p-3 pl-4 font-mono text-xs text-gray-500">{{ index + 1 }}</td>
                                    <td class="p-3">
                                        <div class="flex flex-col sm:flex-row sm:items-center gap-1.5">
                                            <span class="font-medium text-gray-900">{{ getItemName(row) }}</span>
                                            <span class="inline-flex items-center px-2 py-0.5 rounded text-xs font-mono font-medium bg-gray-100 text-gray-700 w-fit">
                                                {{ getItemCode(row) }}
                                            </span>
                                        </div>
                                    </td>

                                    <!-- Batch Selection -->
                                    <td v-if="hasBatchItems" class="p-3">
                                        <template v-if="isRowBatchItem(row)">
                                            <button type="button"
                                                    :disabled="!form.showSaveBtn"
                                                    @click="openBatchModal(index)"
                                                    class="w-full text-left px-2.5 py-1.5 rounded-lg text-xs font-mono border transition flex items-center justify-between disabled:opacity-60 disabled:cursor-not-allowed"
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
                                        <input type="number"
                                               step="0.01"
                                               min="0"
                                               v-model.number="row.price"
                                               required
                                               :disabled="!form.showSaveBtn || Boolean(form.saleOrderNo)"
                                               class="w-full px-3 py-1.5 border border-gray-300 rounded-lg text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none disabled:bg-gray-100 disabled:text-gray-500 disabled:cursor-not-allowed"
                                               placeholder="0.00">
                                    </td>
                                    <td class="p-3">
                                        <input type="number"
                                               step="0.01"
                                               min="0.01"
                                               v-model.number="row.qty"
                                               required
                                               :disabled="!form.showSaveBtn"
                                               class="w-full px-3 py-1.5 border border-gray-300 rounded-lg text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none disabled:bg-gray-100 disabled:text-gray-500"
                                               placeholder="1.00">
                                    </td>
                                    <td class="p-3">
                                        <textarea v-model="row.remark"
                                                  :disabled="!form.showSaveBtn"
                                                  class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none disabled:bg-gray-100 disabled:text-gray-500"
                                                  placeholder=""
                                                  rows="1"></textarea>
                                    </td>
                                    <td v-if="form.showSaveBtn" class="p-3 pr-4 text-right">
                                        <button type="button"
                                                @click="removeItemRow(index)"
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
                                <span>Total Issued Qty:</span>
                                <span class="font-mono text-indigo-600">{{ computedTotalQty.toFixed(2) }}</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Approval Workflow -->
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
                    <button v-if="form.showSaveBtn"
                            type="submit"
                            @click="form.formSubmit = false"
                            class="bg-gray-700 hover:bg-gray-800 text-white font-medium py-2.5 px-6 rounded-lg shadow-sm transition">
                        Save As Draft
                    </button>
                    <button v-if="form.showSaveBtn"
                            type="submit"
                            @click="form.formSubmit = true"
                            class="bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-2.5 px-6 rounded-lg shadow-sm transition">
                        Save
                    </button>
                    <button type="button"
                            @click="closeForm"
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
                        <h3 class="text-base font-bold text-gray-900">Batch &amp; Expiration Date</h3>
                        <p v-if="batchModal.row" class="text-xs text-gray-500 mt-0.5">
                            {{ getItemCode(batchModal.row) }} — {{ getItemName(batchModal.row) }}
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
                                    <button type="button"
                                            @click="selectBatchFromList(batch)"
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
                        <button type="button"
                                @click="changeBatchListPage(-1)"
                                :disabled="batchListModal.currentPage === 0 || batchListModal.isLoading"
                                class="px-3 py-1.5 border border-gray-300 rounded-lg bg-white text-gray-700 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed">
                            Previous
                        </button>
                        <span>Page {{ batchListModal.currentPage + 1 }} of {{ batchListModal.totalPages || 1 }}</span>
                        <button type="button"
                                @click="changeBatchListPage(1)"
                                :disabled="(batchListModal.currentPage + 1) >= batchListModal.totalPages || batchListModal.isLoading"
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
            goodsIssuedList: [],
            saleOrderList: [],
            businessLocationsList: [],
            itemsList: [],
            totalCount: 0,
            currentPage: 0,
            pageSize: 10,
            totalPages: 1,
            isFormOpen: false,
            isEditing: false,
            isLoadingSoItems: false,
            soFetchSeq: 0,

            // Server-Side Item Search Bar State
            itemSearchText: '',
            itemSearchResults: [],
            isSearchingItems: false,
            itemSearchTimer: null,
            itemSearchSeq: 0,
            showItemDropdown: false,
            highlightedItemIndex: 0,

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

            // Approval workflow (loaded from /api/v1/approval-settings & /api/v1/approver-permissions)
            formType: 4,
            approvalRequired: false,
            numOfRequiredApprovalUsers: 0,
            approvers: [],
            approverPermissions: [],

            searchQuery: {
                goodsIssuedNo: '',
                referenceFormNo: '',
                fromDate: '',
                toDate: '',
                formStatus: ''
            },
            form: {
                id: null,
                goodsIssuedNo: '',
                goodsIssuedDate: new Date().toISOString().split('T')[0],
                saleOrderNo: '',
                businessLocationId: '',
                remark: '',
                formSubmit: false,
                showSaveBtn: true,
                requestId: '',
                itemList: []
            },
            backendUrl: 'http://localhost:8081/api/v1/goods-issueds',
            soUrl: 'http://localhost:8081/api/v1/sale-orders',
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
        document.addEventListener('click', this.handleOutsideSearchClick);
        this.fetchSaleOrder([1, 2]);
        this.fetchBusinessLocations();
        this.fetchItems();
        this.fetchApprovalSettings();
        this.fetchApproverPermissions();
        this.searchGoodsIssued();
    },
    beforeUnmount() {
        clearTimeout(this.itemSearchTimer);
        if (this.batchListModal.searchTimer) {
            clearTimeout(this.batchListModal.searchTimer);
        }
        document.removeEventListener('click', this.handleOutsideSearchClick);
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
            const code = loc.locationCode || loc.code || '';
            const name = loc.locationName || loc.name || '';
            if (code && name) return `${code} - ${name}`;
            return name || code || `Location #${loc.id}`;
        },

        async fetchBusinessLocations() {
            try {
                const response = await fetch(`${this.businessLocationUrl}`, {
                    method: 'GET',
                    headers: { 'Content-Type': 'application/json' }
                });
                const result = await response.json();
                if (response.ok || result.code === 91) {
                    const data = result.data;
                    this.businessLocationsList = Array.isArray(data)
                        ? data
                        : (data?.list || (Array.isArray(result) ? result : []));
                }
            } catch (error) {
                console.error('Failed to fetch business locations:', error);
            }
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
        //  SALE ORDER & CATALOG LOOKUPS
        // ──────────────────────────────────────────────────────────────
        async onSaleOrderChange() {
            const soNo = this.form.saleOrderNo;
            if (!soNo) {
                this.form.itemList = [];
                return;
            }

            const seq = ++this.soFetchSeq;
            this.isLoadingSoItems = true;
            try {
                const response = await fetch(`${this.soUrl}/code/${encodeURIComponent(soNo)}`, {
                    method: 'GET',
                    headers: { 'Content-Type': 'application/json' }
                });
                const result = await response.json();
                if (seq !== this.soFetchSeq) return;

                if (response.ok || result.code === 91) {
                    const data = result.data || result;

                    if (data.businessLocationId != null) {
                        this.form.businessLocationId = Number(data.businessLocationId);
                    } else if (data.businessLocation?.id != null) {
                        this.form.businessLocationId = Number(data.businessLocation.id);
                    }

                    const rawItems = Array.isArray(data.itemList) ? data.itemList : [];
                    const mappedRows = rawItems.map(item => this.buildRowFromSoItem(item));

                    await Promise.all(
                        mappedRows
                            .filter(row => row.batchId && (!row.batchNo || !row.expirationDate))
                            .map(row => this.hydrateRowBatchDetails(row))
                    );

                    if (seq !== this.soFetchSeq) return;
                    this.form.itemList = mappedRows;
                } else {
                    this.notify(result.message || 'Failed to load items for selected Sale Order', 'error');
                }
            } catch (error) {
                if (seq !== this.soFetchSeq) return;
                console.error('Failed to fetch Sale Order items by code:', error);
                this.notify('Error loading items from Sale Order', 'error');
            } finally {
                if (seq === this.soFetchSeq) {
                    this.isLoadingSoItems = false;
                }
            }
        },

        buildRowFromSoItem(soItem) {
            const catalog = this.findCatalogItem(soItem.itemId || soItem.id);
            const itemId = Number(soItem.itemId || (catalog ? catalog.id : 0));
            const rawBatchId = soItem.batchId ?? soItem.batch?.id ?? soItem.batch?.batchId ?? null;
            const batchId = rawBatchId != null && rawBatchId !== '' ? Number(rawBatchId) : null;
            const batchNo = soItem.batchNo || soItem.batchNumber || soItem.batch?.batchNo || soItem.batch?.batchNumber || '';
            const expirationDate = soItem.expirationDate || soItem.expiryDate || soItem.batch?.expiryDate || soItem.batch?.expirationDate || '';
            const batchItem = typeof soItem.batchItem === 'boolean'
                ? soItem.batchItem
                : Boolean(batchId || batchNo || (catalog && catalog.batchItem));
            const qty = soItem.remainingQty ?? soItem.qty ?? 1;

            return {
                _uid: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
                id: null,
                itemId,
                itemCode: soItem.itemCode || (catalog ? catalog.itemCode : ''),
                itemName: soItem.itemName || (catalog ? catalog.itemName : ''),
                batchItem,
                batchId,
                batchNo,
                expirationDate,
                price: Number(soItem.price ?? this.getCatalogItemPrice(catalog) ?? 0),
                qty: Number(qty) || 1,
                remark: soItem.remark || '',
                justUpdated: false
            };
        },

        async fetchSaleOrder(formStatusList) {
            try {
                const response = await fetch(`${this.soUrl}/search`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ formStatus: formStatusList, page: 0, pageSize: 100 })
                });
                const result = await response.json();
                if (response.ok) {
                    this.saleOrderList = result.data?.list || [];
                }
            } catch (error) {
                console.error('Failed to fetch sale orders list:', error);
            }
        },

        async fetchItems() {
            try {
                const response = await fetch(`${this.itemUrl}`);
                const result = await response.json();
                if (response.ok || result.code === 91) {
                    this.itemsList = Array.isArray(result.data) ? result.data : (result.data?.list || []);
                }
            } catch (error) {
                console.error('Failed to fetch items list:', error);
            }
        },

        async fetchItemsFromServer(keyword) {
            const query = keyword.trim();
            if (!query) {
                this.itemSearchResults = [];
                this.isSearchingItems = false;
                return;
            }

            const requestSeq = ++this.itemSearchSeq;
            this.isSearchingItems = true;

            try {
                const response = await fetch(`${this.itemUrl}/search`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        keyword: query,
                        itemName: query,
                        itemCode: query,
                        page: 0,
                        pageSize: 15
                    })
                });

                const result = await response.json();
                if (requestSeq !== this.itemSearchSeq) return;

                if (response.ok) {
                    const data = result.data;
                    let list = Array.isArray(data) ? data : (data?.list || []);
                    if (list.length === 0 && this.itemsList.length > 0) {
                        const q = query.toLowerCase();
                        list = this.itemsList.filter(i =>
                            (i.itemCode && i.itemCode.toLowerCase().includes(q)) ||
                            (i.itemName && i.itemName.toLowerCase().includes(q))
                        );
                    }
                    this.itemSearchResults = list;
                    this.highlightedItemIndex = 0;
                } else {
                    this.itemSearchResults = [];
                }
            } catch (error) {
                if (requestSeq === this.itemSearchSeq) {
                    const q = query.toLowerCase();
                    this.itemSearchResults = (this.itemsList || []).filter(i =>
                        (i.itemCode && i.itemCode.toLowerCase().includes(q)) ||
                        (i.itemName && i.itemName.toLowerCase().includes(q))
                    );
                    this.highlightedItemIndex = 0;
                }
            } finally {
                if (requestSeq === this.itemSearchSeq) {
                    this.isSearchingItems = false;
                }
            }
        },

        // ──────────────────────────────────────────────────────────────
        //  ITEM SEARCH & ROW HELPERS
        // ──────────────────────────────────────────────────────────────
        handleOutsideSearchClick(e) {
            if (this.$refs.itemSearchContainer && !this.$refs.itemSearchContainer.contains(e.target)) {
                this.showItemDropdown = false;
            }
        },

        onItemSearchFocus() {
            if (this.itemSearchText.trim().length > 0) {
                this.showItemDropdown = true;
                if (this.itemSearchResults.length === 0) {
                    this.fetchItemsFromServer(this.itemSearchText.trim());
                }
            }
        },

        onItemSearchInput() {
            this.showItemDropdown = true;
            this.highlightedItemIndex = 0;
            clearTimeout(this.itemSearchTimer);

            const query = this.itemSearchText.trim();
            if (!query) {
                this.itemSearchResults = [];
                this.isSearchingItems = false;
                return;
            }

            this.isSearchingItems = true;
            this.itemSearchTimer = setTimeout(() => {
                this.fetchItemsFromServer(query);
            }, 300);
        },

        moveItemHighlight(step) {
            if (!this.itemSearchResults.length) return;
            const len = this.itemSearchResults.length;
            this.highlightedItemIndex = (this.highlightedItemIndex + step + len) % len;
        },

        isItemInList(itemId) {
            return this.form.itemList.some(row => Number(row.itemId) === Number(itemId));
        },

        getCatalogItemPrice(item) {
            if (!item) return 0;
            return item.salePrice ?? item.price ?? item.unitPrice ?? 0;
        },

        async handleItemEnterAdd() {
            const q = this.itemSearchText.trim();
            if (!q) return;

            if (this.isSearchingItems || this.itemSearchResults.length === 0) {
                clearTimeout(this.itemSearchTimer);
                await this.fetchItemsFromServer(q);
            }

            if (this.itemSearchResults.length > 0) {
                const selected = this.itemSearchResults[this.highlightedItemIndex] || this.itemSearchResults[0];
                this.addCatalogItemToOrder(selected);
            } else {
                this.notify(`No matching item found for "${q}"`, 'error');
            }
        },

        addCatalogItemToOrder(item) {
            if (!item || !item.id) return;
            const existingRow = this.form.itemList.find(row => Number(row.itemId) === Number(item.id));
            if (existingRow) {
                existingRow.qty = (Number(existingRow.qty) || 0) + 1;
                this.triggerRowHighlight(existingRow);
            } else {
                const newRow = {
                    _uid: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
                    id: null,
                    itemId: Number(item.id),
                    itemCode: item.itemCode || '',
                    itemName: item.itemName || '',
                    batchItem: Boolean(item.batchItem),
                    batchId: null,
                    batchNo: '',
                    expirationDate: '',
                    price: Number(this.getCatalogItemPrice(item)),
                    qty: 1,
                    remark: item.remark || '',
                    justUpdated: false
                };
                this.form.itemList.push(newRow);
                this.triggerRowHighlight(newRow);
            }
            this.clearItemSearch();
        },

        triggerRowHighlight(row) {
            row.justUpdated = true;
            setTimeout(() => {
                row.justUpdated = false;
            }, 800);
        },

        clearItemSearch() {
            clearTimeout(this.itemSearchTimer);
            this.itemSearchSeq++;
            this.itemSearchText = '';
            this.itemSearchResults = [];
            this.isSearchingItems = false;
            this.showItemDropdown = false;
            this.highlightedItemIndex = 0;
        },

        findCatalogItem(itemId) {
            const idNum = Number(itemId);
            return (
                this.itemSearchResults.find(i => Number(i.id) === idNum) ||
                this.itemsList.find(i => Number(i.id) === idNum) ||
                null
            );
        },

        getItemName(row) {
            return row.itemName || this.findCatalogItem(row.itemId)?.itemName || `Item #${row.itemId}`;
        },

        getItemCode(row) {
            return row.itemCode || this.findCatalogItem(row.itemId)?.itemCode || '-';
        },

        isRowBatchItem(row) {
            if (!row) return false;
            if (typeof row.batchItem === 'boolean') return row.batchItem;
            if (row.batchId || row.batchNo) return true;
            const found = this.findCatalogItem(row.itemId);
            return found ? Boolean(found.batchItem) : false;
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

        openBatchModal(rowIndex) {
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

            if (!this.batchModal.selectedBatchNo) {
                this.notify('Please browse and select a batch number.', 'error');
                return;
            }

            row.batchId = this.batchModal.selectedBatchId ?? null;
            row.batchNo = this.batchModal.selectedBatchNo;
            row.expirationDate = this.batchModal.expirationDate || '';
            this.closeBatchModal();
        },

        openBatchListModal() {
            const row = this.batchModal.row;
            if (!row) return;

            this.batchListModal.itemId = row.itemId;
            this.batchListModal.itemName = this.getItemName(row);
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

        // ──────────────────────────────────────────────────────────────
        //  GOODS ISSUED LIST / FORM
        // ──────────────────────────────────────────────────────────────
        async searchGoodsIssued() {
            try {
                const payload = {
                    goodsIssuedNo: this.searchQuery.goodsIssuedNo || null,
                    referenceFormNo: this.searchQuery.referenceFormNo || null,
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
                    this.goodsIssuedList = pageResult.list || [];
                    this.totalCount = pageResult.totalCount || 0;
                    this.totalPages = Math.ceil(this.totalCount / this.pageSize) || 1;
                }
            } catch (error) {
                console.error('Failed to search goods issued:', error);
            }
        },

        formatDate(dateString) {
            if (!dateString) return '-';
            const date = new Date(dateString);
            return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        },

        handleSearch() {
            this.currentPage = 0;
            this.searchGoodsIssued();
        },

        resetSearch() {
            this.searchQuery = { goodsIssuedNo: '', referenceFormNo: '', fromDate: '', toDate: '', formStatus: '' };
            this.currentPage = 0;
            this.searchGoodsIssued();
        },

        changePage(direction) {
            this.currentPage += direction;
            this.searchGoodsIssued();
        },

        openCreateForm() {
            this.isEditing = false;
            this.clearItemSearch();
            this.fetchSaleOrder([1, 2]);
            if (this.businessLocationsList.length === 0) {
                this.fetchBusinessLocations();
            }

            this.form = {
                id: null,
                goodsIssuedNo: '',
                goodsIssuedDate: new Date().toISOString().split('T')[0],
                saleOrderNo: '',
                businessLocationId: '',
                remark: '',
                formSubmit: false,
                showSaveBtn: true,
                requestId: crypto.randomUUID(),
                itemList: []
            };

            this.approvers = Array.from(
                { length: this.numOfRequiredApprovalUsers },
                () => ({ userId: '', approvalStatus: null, reviewedTime: null })
            );

            this.isFormOpen = true;
        },

        normalizeLoadedItem(raw) {
            const catalog = this.findCatalogItem(raw.itemId);
            const rawBatchId = raw.batchId;
            const batchId = rawBatchId != null && rawBatchId !== '' ? Number(rawBatchId) : null;
            const batchNo = raw.batchNo || raw.batchNumber || raw.batch?.batchNo || raw.batch?.batchNumber || '';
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
                batchItem,
                batchId,
                batchNo,
                expirationDate,
                price: Number(raw.price ?? 0),
                qty: Number(raw.qty ?? 1),
                remark: raw.remark || '',
                justUpdated: false
            };
        },

        async editGoodsIssued(gi) {
            try {
                this.requestId = crypto.randomUUID();
                this.isEditing = true;
                this.clearItemSearch();
                await this.fetchSaleOrder([1, 2, 3]);
                if (this.businessLocationsList.length === 0) {
                    await this.fetchBusinessLocations();
                }

                const response = await fetch(`${this.backendUrl}/${gi.id}`, {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-Request-ID': this.requestId
                    }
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
                        goodsIssuedNo: data.goodsIssuedNo,
                        goodsIssuedDate: data.goodsIssuedDate || new Date().toISOString().split('T')[0],
                        saleOrderNo: data.referenceFormNo || '',
                        businessLocationId: data.businessLocationId,
                        remark: data.remark || '',
                        formSubmit: false,
                        showSaveBtn: data.editable !== undefined ? data.editable : true,
                        requestId: crypto.randomUUID(),
                        itemList: normalizedItems
                    };

                    this.approvers = Array.from(
                        { length: this.numOfRequiredApprovalUsers },
                        () => ({ userId: '', approvalStatus: null, reviewedTime: null })
                    );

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
                    this.notify('Error: ' + (result.message || 'Failed to fetch goods issued details'), 'error');
                    this.isEditing = false;
                }
            } catch (error) {
                console.error('Failed to fetch goods issued details:', error);
                this.notify('An error occurred while loading goods issued.', 'error');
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

        buildItemPayload(item) {
            const payload = {
                itemId: parseInt(item.itemId),
                price: Number(item.price),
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

        async submitForm() {
            if (!this.form.businessLocationId) {
                this.notify('Please select a business location.', 'error');
                return;
            }

            if (this.form.itemList.length === 0) {
                this.notify('Please add at least one item row.', 'error');
                return;
            }

            for (const row of this.form.itemList) {
                if (this.isRowBatchItem(row) && !row.batchNo) {
                    this.notify(`Please select or add a batch number for ${this.getItemName(row)}.`, 'error');
                    return;
                }
            }

            if (this.isEditing) {
                await this.updateGoodsIssued();
            } else {
                await this.createGoodsIssued();
            }
        },

        async createGoodsIssued() {
            try {
                const payload = {
                    goodsIssuedDate: this.form.goodsIssuedDate,
                    referenceFormNo: this.form.saleOrderNo || null,
                    businessLocationId: Number(this.form.businessLocationId),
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
                    this.notify('Goods Issued created successfully!', 'success');
                    this.isFormOpen = false;
                    this.searchGoodsIssued();
                } else {
                    this.notify('Error: ' + (result.message || 'Failed to create goods issued'), 'error');
                }
            } catch (error) {
                console.error('Failed to create goods issued:', error);
            }
        },

        async updateGoodsIssued() {
            try {
                const payload = {
                    id: this.form.id,
                    goodsIssuedDate: this.form.goodsIssuedDate,
                    referenceFormNo: this.form.saleOrderNo || null,
                    businessLocationId: Number(this.form.businessLocationId),
                    remark: this.form.remark || '',
                    formSubmit: this.form.formSubmit,
                    approvalUserIdAndLevel: this.buildApprovalUserIdAndLevelPayload(),
                    itemList: this.form.itemList.map(item => this.buildItemPayload(item))
                };

                const response = await fetch(this.backendUrl, {
                    method: 'PATCH',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-Request-ID': this.requestId
                    },
                    body: JSON.stringify(payload)
                });
                const result = await response.json();
                if (response.ok) {
                    this.notify('Goods Issued updated successfully!', 'success');
                    this.isFormOpen = false;
                    this.searchGoodsIssued();
                } else {
                    this.notify('Error: ' + (result.message || 'Failed to update goods issued'), 'error');
                }
            } catch (error) {
                console.error('Failed to update goods issued:', error);
            }
        }
    }
};