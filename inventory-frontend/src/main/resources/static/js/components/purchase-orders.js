const PurchaseOrderView = {
    template: `
    <div class="max-w-7xl mx-auto p-6">
        
        <!-- Header -->
        <header class="flex justify-between items-center mb-6 pb-4 border-b border-gray-200">
            <div>
                <h1 class="text-2xl font-bold text-gray-900">Purchase Order Management</h1>
                <p class="text-sm text-gray-500">Inventory System — Master Data</p>
            </div>
            <div class="flex space-x-3">
                <button v-if="!isFormOpen" @click="openCreateForm" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg shadow-sm text-sm font-medium transition flex items-center space-x-1">
                    <span>➕ Create Purchase Order</span>
                </button>
                <button v-if="isFormOpen" @click="closeForm" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg shadow-sm text-sm font-medium transition flex items-center space-x-1">
                    <span>← Back to List</span>
                </button>
                <button @click="searchPurchaseOrders" class="px-4 py-2 bg-white border border-gray-300 rounded-lg shadow-sm text-sm font-medium text-gray-700 hover:bg-gray-50 transition">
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
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">PO Number</label>
                        <input type="text" v-model="searchQuery.purchaseOrderNo" placeholder="Search PO No..."
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none">
                    </div>
                    <div>
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Supplier</label>
                        <select v-model.number="searchQuery.supplierId"
                                class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-indigo-500 outline-none">
                            <option value="">All Suppliers</option>
                            <option v-for="sup in suppliers" :key="sup.id" :value="sup.id">{{ sup.name }}</option>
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

            <!-- Purchase Order Table Panel with Pagination -->
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden flex flex-col justify-between">
                <div>
                    <div class="p-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                        <h2 class="font-semibold text-gray-800">Purchase Order List</h2>
                        <span class="text-xs font-medium px-2.5 py-1 bg-indigo-100 text-indigo-800 rounded-full">
                            Total: {{ totalCount }}
                        </span>
                    </div>

                    <div class="overflow-x-auto">
                        <table class="w-full text-left border-collapse text-sm">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-200 text-gray-500 font-medium">
                                    <th class="p-3 pl-4">No</th>
                                    <th class="p-3">PO No</th>
                                    <th class="p-3">Supplier</th>
                                    <th class="p-3">Date</th>
                                    <th class="p-3">Total Qty</th>
                                    <th class="p-3">Total Amount (MMK)</th>
                                    <th class="p-3">Status</th>
                                    <th class="p-3">Created At</th>
                                    <th class="p-3 pr-4 text-right">Actions</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-if="purchaseOrders.length === 0">
                                    <td colspan="9" class="text-center py-12 text-gray-400">
                                        No purchase orders found.
                                    </td>
                                </tr>
                                <tr v-for="(po, index) in purchaseOrders" :key="po.id" class="hover:bg-gray-50 transition">
                                    <td class="p-3 pl-4 font-mono text-xs text-gray-500">{{ (currentPage * pageSize) + index + 1 }}</td>
                                    <td class="p-3 font-mono font-medium text-indigo-600">{{ po.purchaseOrderNo || '-' }}</td>
                                    <td class="p-3 text-gray-900 font-medium">{{ po.supplierName || '-' }}</td>
                                    <td class="p-3 text-gray-600">{{ po.purchaseDate || '-' }}</td>
                                    <td class="p-3 text-gray-600 font-mono">{{ po.totalQty || '0.00' }}</td>
                                    <td class="p-3 text-gray-900 font-semibold font-mono">{{ po.totalAmount ? 'MMK ' + po.totalAmount.toFixed(2) : 'MMK 0.00' }}</td>
                                    <td class="p-3">
                                        <span class="px-2.5 py-1 text-xs font-semibold rounded-full"
                                              :class="{
                                                  'bg-green-100 text-green-800': getStatusCode(po.formStatus) === 1,
                                                  'bg-blue-100 text-blue-800': getStatusCode(po.formStatus) === 2,
                                                  'bg-purple-100 text-purple-800': getStatusCode(po.formStatus) === 3,
                                                  'bg-amber-100 text-amber-800': getStatusCode(po.formStatus) === 21 || getStatusCode(po.formStatus) === 83
                                              }">
                                            {{ getStatusLabel(po.formStatus) }}
                                        </span>
                                    </td>
                                    <td class="p-3 text-xs text-gray-500">{{ formatDate(po.createdTime) }}</td>
                                    <td class="p-3 pr-4 text-right">
                                        <button @click="editPurchaseOrder(po)" 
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
                    {{ isEditing ? 'Edit Purchase Order' + (form.purchaseOrderNo ? ' (' + form.purchaseOrderNo + ')' : '') : 'Create New Purchase Order' }}
                </h2>
                <button @click="closeForm" class="text-sm text-gray-500 hover:text-gray-700">✕ Cancel</button>
            </div>

            <form @submit.prevent="submitForm" class="space-y-6">
                <!-- Master Info Grid -->
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6 bg-gray-50 p-4 rounded-xl border border-gray-200">
                    <div v-if="isEditing">
                        <label class="block text-sm font-medium text-gray-700 mb-1">Purchase Order No</label>
                        <input type="text"
                               :value="form.purchaseOrderNo" 
                               disabled
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition">
                    </div>
                    
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Supplier *</label>
                        <select v-model.number="form.supplierId" required
                                :disabled="!form.showSaveBtn"
                                class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition">
                            <option value="" disabled>Select Supplier</option>
                            <option v-for="sup in suppliers" :key="sup.id" :value="sup.id">{{ sup.name }}</option>
                        </select>
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Purchase Date *</label>
                        <input type="date" v-model="form.purchaseDate" required
                               :disabled="!form.showSaveBtn"
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition">
                    </div>
                    
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Remark</label>
                        <textarea v-model="form.remark"
                               :disabled="!form.showSaveBtn"
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition"
                               rows="2"></textarea>
                    </div>
                </div>

                <!-- Item List Section -->
                <div>
                    <!-- Header with Search Box -->
                    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-3 mb-3">
                        <div class="flex items-center gap-2 shrink-0">
                            <h3 class="text-md font-semibold text-gray-800">Purchase Order Items *</h3>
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
                                   @focus="showItemDropdown = true"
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
                                            @click="addCatalogItemToOrder(item)"
                                            @mouseenter="highlightedItemIndex = idx"
                                            :class="idx === highlightedItemIndex ? 'bg-indigo-50' : 'hover:bg-gray-50'"
                                            class="w-full px-3.5 py-2.5 text-left flex items-center justify-between transition">
                                        <div>
                                            <div class="text-sm font-medium text-gray-900">{{ item.itemName }}</div>
                                            <div class="text-xs text-gray-500 font-mono">{{ item.itemCode }}</div>
                                        </div>
                                        <div class="text-right">
                                            <div class="text-xs font-mono font-semibold text-indigo-600">
                                                {{ item.purchasePrice ? 'MMK ' + Number(item.purchasePrice).toFixed(2) : '' }}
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
                                    <th class="p-3 w-32">Unit</th>
                                    <th class="p-3 w-36">Price (MMK)</th>
                                    <th class="p-3 w-36">Quantity</th>
                                    <th class="p-3 w-36">Discount</th>
                                    <th class="p-3 w-40">Total Amount</th>
                                    <th class="p-3 w-60">Remark</th>
                                    <th v-if="form.showSaveBtn" class="p-3 pr-4 w-24 text-right">Action</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-if="form.itemList.length === 0">
                                    <td colspan="9" class="text-center py-8 text-gray-400">
                                        No items added yet. Search an item above and press Enter to begin.
                                    </td>
                                </tr>
                                <tr v-for="(row, index) in form.itemList" 
                                    :key="row.itemId || index" 
                                    :class="row.justUpdated ? 'bg-indigo-50/70' : 'hover:bg-gray-50'"
                                    class="transition-colors duration-300">
                                    <td class="p-3 pl-4 font-mono text-xs text-gray-500">{{ index + 1 }}</td>
                                    
                                    <!-- Item Display (Name + Code) -->
                                    <td class="p-3">
                                        <div class="flex flex-col sm:flex-row sm:items-center gap-1.5">
                                            <span class="font-medium text-gray-900">{{ getItemName(row) }}</span>
                                            <span class="inline-flex items-center px-2 py-0.5 rounded text-xs font-mono font-medium bg-gray-100 text-gray-700 w-fit">
                                                {{ getItemCode(row) }}
                                            </span>
                                        </div>
                                    </td>

                                    <!-- Unit Selection -->
                                    <td class="p-3">
                                        <select v-model="row.unitId" required
                                                :disabled="!form.showSaveBtn"
                                                class="w-full px-3 py-1.5 border border-gray-300 rounded-lg bg-white text-sm font-medium focus:ring-2 focus:ring-indigo-500 outline-none">
                                            <option v-for="u in availableUnits" :key="u.id" :value="u.id">{{ u.name }}</option>
                                        </select>
                                    </td>

                                    <!-- Price -->
                                    <td class="p-3">
                                        <input type="number" step="0.01" min="0" v-model.number="row.price" required
                                               :disabled="!form.showSaveBtn"
                                               class="w-full px-3 py-1.5 border border-gray-300 rounded-lg text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none"
                                               placeholder="0.00">
                                    </td>

                                    <!-- Quantity -->
                                    <td class="p-3">
                                        <input type="number" step="0.01" min="0.01" v-model.number="row.qty" required
                                               :disabled="!form.showSaveBtn"
                                               class="w-full px-3 py-1.5 border border-gray-300 rounded-lg text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none"
                                               placeholder="1.00">
                                    </td>
                                    
                                    <td class="p-3">
                                        <input type="text" v-model="row.discountRate"
                                                :disabled="!form.showSaveBtn"
                                                class="w-full px-3 py-1.5 border border-gray-300 rounded-lg text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none"
                                                placeholder="">
                                    </td>

                                    <!-- Total Amount -->
                                    <td class="p-3 font-mono font-semibold text-gray-800 whitespace-nowrap">
                                        {{ 'MMK ' + calculateRowTotal(row).toFixed(2) }}
                                        <div v-if="getRowDiscountAmount(row) > 0" class="text-[11px] font-normal text-red-500">
                                            − MMK {{ getRowDiscountAmount(row).toFixed(2) }}
                                        </div>
                                    </td>

                                    <td class="p-3">
                                        <textarea v-model="row.remark"
                                                :disabled="!form.showSaveBtn"
                                                class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none"
                                                placeholder="" rows="1"></textarea>
                                    </td>
                                    
                                    <!-- Remove Action -->
                                    <td v-if="form.showSaveBtn" class="p-3 pr-4 text-right">
                                        <button type="button" @click="removeItemRow(index)" 
                                                class="text-xs bg-red-50 hover:bg-red-100 text-red-600 font-medium px-2.5 py-1.5 rounded-md transition border border-red-200">
                                            🗑️ Remove
                                        </button>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>

                    <!-- Grand Totals Summary Box with Discount -->
                    <div class="mt-4 flex justify-end">
                        <div class="bg-gray-50 p-4 rounded-xl border border-gray-200 w-80 space-y-2.5 text-sm">
                            <div class="flex justify-between text-gray-600">
                                <span>Total Quantity:</span>
                                <span class="font-mono font-medium">{{ computedTotalQty.toFixed(2) }}</span>
                            </div>
                            <div class="flex justify-between text-gray-600">
                                <span>Subtotal:</span>
                                <span class="font-mono font-medium">{{ 'MMK ' + computedSubTotal.toFixed(2) }}</span>
                            </div>
                            <div class="flex justify-between items-center gap-3 text-gray-600">
                                <label for="poDiscount" class="shrink-0">Discount (MMK):</label>
                                <input id="poDiscount"
                                       type="text"
                                       inputmode="text"
                                       v-model="form.discountRate"
                                       placeholder="0.00"
                                       class="w-32 px-2.5 py-1 text-right border border-gray-300 rounded-lg bg-white text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none">
                            </div>
                            
                            <div v-if="form.discountRate !== '' && form.discountRate !== null"
                                 class="flex justify-end -mt-1.5 text-[11px]">
                                <span class="font-mono"
                                      :class="computedDiscountAmount > 0 ? 'text-red-500' : 'text-gray-400'">
                                    − MMK {{ computedDiscountAmount.toFixed(2) }}
                                </span>
                            </div>
                            <div class="flex justify-between text-gray-900 font-bold text-base border-t border-gray-200 pt-2">
                                <span>Grand Total:</span>
                                <span class="font-mono text-indigo-600">{{ 'MMK ' + computedGrandTotal.toFixed(2) }}</span>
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
                                        class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition">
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
        

    </div>
    `,
    data() {
        return {
            purchaseOrders: [],
            suppliers: [],
            availableUnits: [
                { id: 1, name: 'kg' },
                { id: 2, name: 'pcs' },
                { id: 3, name: 'pkt' }
            ],
            totalCount: 0,
            currentPage: 0,
            pageSize: 10,
            totalPages: 1,
            isFormOpen: false,
            isEditing: false,
            // Server-Side Item Search Bar State
            itemSearchText: '',
            itemSearchResults: [],
            isSearchingItems: false,
            itemSearchTimer: null,
            itemSearchSeq: 0,
            showItemDropdown: false,
            highlightedItemIndex: 0,

            // Approval workflow (loaded from /api/v1/approval-settings?formType=1 & /api/v1/approver-permissions?formType=1)
            formType: 1,
            approvalRequired: false,
            numOfRequiredApprovalUsers: 0,
            approvers: [],              // [{ userId, approvalStatus, reviewedTime }, ...] — one entry per required stage
            approverPermissions: [],    // populated from /api/v1/approver-permissions?formType=1

            searchQuery: {
                purchaseOrderNo: '',
                supplierId: '',
                fromDate: '',
                toDate: '',
                formStatus: ''
            },
            form: {
                id: null,
                purchaseOrderNo: '',
                supplierId: '',
                purchaseDate: new Date().toISOString().split('T')[0],
                discountRate: null,
                itemList: [],
                remark: '',
                formSubmit: false,
                showSaveBtn: true
            },
            backendUrl: 'http://localhost:8081/api/v1/purchase-orders',
            supplierUrl: 'http://localhost:8081/api/v1/business-partners',
            itemUrl: 'http://localhost:8081/api/v1/items',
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
            return this.form.itemList.reduce((sum, row) => sum + (Number(row.qty) || 0), 0);
        },
        computedSubTotal() {
            return this.form.itemList.reduce((sum, row) => sum + this.calculateRowTotal(row), 0);
        },
        computedDiscountAmount() {
            return this.parseDiscountInput(this.form.discountRate, this.computedSubTotal);
        },
        computedGrandTotal() {
            return Math.max(
                0,
                Math.round((this.computedSubTotal - this.computedDiscountAmount) * 100) / 100
            );
        }
    },
    mounted() {
        document.addEventListener('click', this.handleOutsideSearchClick);
        this.fetchSuppliers();
        this.fetchApprovalSettings();
        this.fetchApproverPermissions();
        this.searchPurchaseOrders();
    },
    beforeUnmount() {
        clearTimeout(this.itemSearchTimer);
        document.removeEventListener('click', this.handleOutsideSearchClick);
    },
    methods: {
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

        async fetchSuppliers() {
            try {
                const response = await fetch(`${this.supplierUrl}`);
                const result = await response.json();
                if (response.ok || result.code === 91) {
                    this.suppliers = (result.data || []).filter(p => p.customer === false || p.isCustomer === false);
                }
            } catch (error) {
                console.error('Failed to fetch suppliers:', error);
            }
        },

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

                // Server shape: { data: { id, formType, approvalRequired, numOfRequiredApprovers } }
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

        /**
         * GET /api/v1/approvals?formId=<id>&formType=<formType>
         *
         * Response: ApiResponse<ApprovalResponseDto>
         * {
         *   data: {
         *     id, formNo, formId, formType,
         *     approvalReviewList: [ { id, approverId, level, approvalStatus, reviewedTime } ]
         *   }
         * }
         *
         * Returns the ApprovalResponseDto (or null on failure).
         */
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
                    this.itemSearchResults = Array.isArray(data) ? data : (data?.list || []);
                    this.highlightedItemIndex = 0;
                } else {
                    this.itemSearchResults = [];
                }
            } catch (error) {
                if (requestSeq === this.itemSearchSeq) {
                    console.error('Failed to search items from server:', error);
                    this.itemSearchResults = [];
                }
            } finally {
                if (requestSeq === this.itemSearchSeq) {
                    this.isSearchingItems = false;
                }
            }
        },

        async searchPurchaseOrders() {
            try {
                const payload = {
                    purchaseOrderNo: this.searchQuery.purchaseOrderNo || null,
                    supplierId: this.searchQuery.supplierId !== '' ? parseInt(this.searchQuery.supplierId) : null,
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
                    this.purchaseOrders = pageResult.list || [];
                    this.totalCount = pageResult.totalCount || 0;
                    this.totalPages = Math.ceil(this.totalCount / this.pageSize) || 1;
                }
            } catch (error) {
                console.error('Failed to search purchase orders:', error);
            }
        },

        formatDate(dateString) {
            if (!dateString) return '-';
            const date = new Date(dateString);
            return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        },

        handleSearch() {
            this.currentPage = 0;
            this.searchPurchaseOrders();
        },

        resetSearch() {
            this.searchQuery = { purchaseOrderNo: '', supplierId: '', fromDate: '', toDate: '', formStatus: '' };
            this.currentPage = 0;
            this.searchPurchaseOrders();
        },

        changePage(direction) {
            this.currentPage += direction;
            this.searchPurchaseOrders();
        },

        // --- Item Search & Row Helpers ---
        handleOutsideSearchClick(e) {
            if (this.$refs.itemSearchContainer && !this.$refs.itemSearchContainer.contains(e.target)) {
                this.showItemDropdown = false;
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

        async handleItemEnterAdd() {
            const q = this.itemSearchText.trim();
            if (!q) return;

            if (this.isSearchingItems) {
                clearTimeout(this.itemSearchTimer);
                await this.fetchItemsFromServer(q);
            }

            if (this.itemSearchResults.length > 0) {
                const selected = this.itemSearchResults[this.highlightedItemIndex] || this.itemSearchResults[0];
                this.addCatalogItemToOrder(selected);
            } else {
                this.$toast(`No matching item found for "${q}"`, 'error');
            }
        },

        addCatalogItemToOrder(item) {
            const existingRow = this.form.itemList.find(row => Number(row.itemId) === Number(item.id));
            if (existingRow) {
                existingRow.qty = (Number(existingRow.qty) || 0) + 1;
                this.triggerRowHighlight(existingRow);
            } else {
                const newRow = {
                    itemId: item.id,
                    itemCode: item.itemCode,
                    itemName: item.itemName,
                    unitId: item.unitId || 1,
                    remark: item.remark,
                    price: Number(item.purchasePrice ?? item.price ?? 0),
                    qty: 1,
                    discountRate: null,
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

        getItemName(row) {
            return row.itemName || `Item #${row.itemId}`;
        },

        getItemCode(row) {
            return row.itemCode || '-';
        },

        // --- Create / Edit / Submit Form ---
        openCreateForm() {
            this.isEditing = false;
            this.clearItemSearch();
            this.form = {
                id: null,
                purchaseOrderNo: '',
                supplierId: '',
                purchaseDate: new Date().toISOString().split('T')[0],
                discountRate: null,
                itemList: [],
                remark: '',
                formSubmit: false,
                showSaveBtn: true,
                requestId: crypto.randomUUID()
            };
            // Reset approvers to a fresh empty set for this PO
            this.approvers = Array.from(
                { length: this.numOfRequiredApprovalUsers },
                () => ({ userId: '', approvalStatus: null, reviewedTime: null })
            );
            this.isFormOpen = true;
        },

        async editPurchaseOrder(po) {
            try {
                this.isEditing = true;
                this.clearItemSearch();

                const response = await fetch(`${this.backendUrl}/${po.id}`, {
                    method: 'GET',
                    headers: { 'Content-Type': 'application/json' }
                });

                const result = await response.json();

                if (response.ok) {
                    const data = result.data;

                    this.form = {
                        id: data.id,
                        purchaseOrderNo: data.purchaseOrderNo,
                        supplierId: data.supplierId,
                        purchaseDate: data.purchaseDate || new Date().toISOString().split('T')[0],
                        discountRate: data.discountRate,
                        remark: data.remark,
                        showSaveBtn: data.submitted,
                        formSubmit: false,
                        itemList: (data.itemList || []).map(item => ({
                            ...item,
                            unitId: item.unitId || 1,
                            justUpdated: false
                        }))
                    };

                    // 1. Start with an empty approvers array sized to the required count
                    this.approvers = Array.from(
                        { length: this.numOfRequiredApprovalUsers },
                        () => ({ userId: '', approvalStatus: null, reviewedTime: null })
                    );

                    // 2. Only fetch saved approvers when approval is required.
                    //    Endpoint: GET /api/v1/approvals?formId=<id>&formType=1
                    //    Response: ApiResponse<ApprovalResponseDto>
                    //    ApprovalResponseDto.approvalReviewList: [{ id, approverId, level, approvalStatus, reviewedTime }]
                    if (this.approvalRequired && this.numOfRequiredApprovalUsers > 0) {
                        const approvalData = await this.fetchApprovalsForForm(data.id, this.formType);
                        const reviewList = approvalData?.approvalReviewList || [];

                        // Map each review DTO to its matching approval card.
                        // `level` is 1-based; `approvers` is 0-based.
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
                }
            } catch (error) {
                console.error('Failed to fetch purchase order:', error);
            }
        },

        closeForm() {
            this.isFormOpen = false;
            this.clearItemSearch();
        },

        removeItemRow(index) {
            this.form.itemList.splice(index, 1);
        },

        /**
         * Accepts: "100%", "15.3%", "100", "0", "" (empty), or a raw number.
         * Returns the discount as an MMK amount, clamped to [0, baseAmount].
         */
        parseDiscountInput(raw, baseAmount) {
            const base = Math.max(0, Number(baseAmount) || 0);
            if (raw === null || raw === undefined) return 0;

            const text = String(raw).trim();
            if (!text) return 0;

            let amount = 0;
            if (text.endsWith('%')) {
                const pct = parseFloat(text.slice(0, -1));
                amount = Number.isNaN(pct) ? 0 : base * (pct / 100);
            } else {
                const flat = parseFloat(text);
                amount = Number.isNaN(flat) ? 0 : flat;
            }

            if (!Number.isFinite(amount) || amount < 0) amount = 0;
            if (amount > base) amount = base;          // never discount below zero
            return Math.round(amount * 100) / 100;     // round to 2 decimals
        },

        /** Discount (in MMK) for a single row. */
        getRowDiscountAmount(row, baseAmount) {
            const base = baseAmount !== undefined
                ? baseAmount
                : (Number(row.price) || 0) * (Number(row.qty) || 0);
            return this.parseDiscountInput(row.discountRate, base);
        },

        calculateRowTotal(row) {
            const price = Number(row.price) || 0;
            const qty   = Number(row.qty)   || 0;
            const base  = price * qty;
            const discountAmount = this.getRowDiscountAmount(row, base);
            return Math.max(0, Math.round((base - discountAmount) * 100) / 100);
        },

        async submitForm() {
            if (this.form.itemList.length === 0) {
                this.$toast('Please add at least one item to the purchase order.', 'error');
                return;
            }

            if (this.isEditing) {
                await this.updatePurchaseOrder();
            } else {
                await this.createPurchaseOrder();
            }
        },

        getDiscountRate(discountRate) {
            if (discountRate === '' || discountRate == 0)
                return null;

            return discountRate;
        },

        /**
         * Build Map<Long, Integer> payload shape:
         * { "<userId>": <level> }
         */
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

        async createPurchaseOrder() {
            try {
                const payload = {
                    purchaseDate: this.form.purchaseDate,
                    supplierId: parseInt(this.form.supplierId),
                    discountRate: this.getDiscountRate(this.form.discountRate),
                    remark: this.form.remark,
                    formSubmit: this.form.formSubmit,
                    approvalUserIdAndLevel: this.buildApprovalUserIdAndLevelPayload(),
                    itemList: this.form.itemList.map(item => ({
                        itemId: parseInt(item.itemId),
                        unitId: item.unitId || 1,
                        price: Number(item.price),
                        qty: Number(item.qty),
                        remark: item.remark,
                        discountRate: this.getDiscountRate(item.discountRate)
                    }))
                };

                const response = await fetch(this.backendUrl, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-Request-ID': this.form.requestId
                    },
                    body: JSON.stringify(payload)
                });
                const result = await response.json();
                if (response.ok) {
                    this.$toast('Purchase Order created successfully!', 'success');
                    this.isFormOpen = false;
                    this.searchPurchaseOrders();
                } else {
                    this.$toast(result.message || 'Failed to create purchase order', 'error');
                }
            } catch (error) {
                console.error('Failed to create purchase order:', error);
            }
        },

        async updatePurchaseOrder() {
            try {
                const payload = {
                    id: this.form.id,
                    purchaseDate: this.form.purchaseDate,
                    supplierId: parseInt(this.form.supplierId),
                    discountRate: this.getDiscountRate(this.form.discountRate),
                    remark: this.form.remark,
                    formSubmit: this.form.formSubmit,
                    approvalUserIdAndLevel: this.buildApprovalUserIdAndLevelPayload(),
                    itemList: this.form.itemList.map(item => ({
                        itemId: parseInt(item.itemId),
                        unitId: item.unitId || 1,
                        price: Number(item.price),
                        qty: Number(item.qty),
                        remark: item.remark,
                        discountRate: this.getDiscountRate(item.discountRate)
                    }))
                };

                const response = await fetch(`${this.backendUrl}`, {
                    method: 'PATCH',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });
                const result = await response.json();
                if (response.ok) {
                    this.$toast('Purchase Order updated successfully!', 'success');
                    this.isFormOpen = false;
                    this.searchPurchaseOrders();
                } else {
                    this.$toast(result.message || 'Failed to update purchase order', 'error');
                }
            } catch (error) {
                console.error('Failed to update purchase order:', error);
            }
        }
    }
};