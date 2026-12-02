const GoodsReceivedApprovalView = {
    // Pluggable query parameters for GET /api/v1/approvals/search
    props: {
        formType: {
            type: [Number, String],
            default: 2
        },
        approverId: {
            type: [Number, String],
            default: 1
        }
    },
    template: `
    <div class="max-w-7xl mx-auto p-6">

        <!-- Header -->
        <header class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-6 pb-4 border-b border-gray-200">
            <div>
                <h1 class="text-2xl font-bold text-gray-900">Goods Received Approval</h1>
                <p class="text-sm text-gray-500">
                    Inventory System — Approval Workflow (Form Type {{ activeFormType }}, Approver #{{ activeApproverId }})
                </p>
            </div>
            <div class="flex items-center gap-3">
                <button v-if="isReviewOpen"
                        type="button"
                        @click="closeReviewForm"
                        class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg shadow-sm text-sm font-medium transition flex items-center space-x-1">
                    <span>← Back to List</span>
                </button>
                <button type="button"
                        @click="isReviewOpen ? openReviewForm(selectedOrder) : searchGoodsReceivedForApproval()"
                        class="px-4 py-2 bg-white border border-gray-300 rounded-lg shadow-sm text-sm font-medium text-gray-700 hover:bg-gray-50 transition">
                    🔄 Refresh
                </button>
            </div>
        </header>

        <!-- Temporary Testing Controls for Approver ID & Form Type -->
        <div class="bg-amber-50/70 border border-amber-200 rounded-xl p-4 mb-6">
            <form @submit.prevent="applyTestParams" class="flex flex-wrap items-end gap-4">
                <div class="w-36">
                    <label class="block text-xs font-semibold text-amber-900 uppercase mb-1">
                        Form Type (Test)
                    </label>
                    <input type="number"
                           min="1"
                           v-model.number="testFormType"
                           @change="applyTestParams"
                           placeholder="2"
                           class="w-full px-3 py-1.5 border border-amber-300 rounded-lg bg-white text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none">
                </div>

                <div class="w-36">
                    <label class="block text-xs font-semibold text-amber-900 uppercase mb-1">
                        Approver ID (Test)
                    </label>
                    <input type="number"
                           min="1"
                           v-model.number="testApproverId"
                           @change="applyTestParams"
                           placeholder="1"
                           class="w-full px-3 py-1.5 border border-amber-300 rounded-lg bg-white text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none">
                </div>

                <button type="submit"
                        class="px-4 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-medium shadow-sm transition">
                    Apply
                </button>

                <span class="text-xs text-amber-800 font-mono">
                    GET /api/v1/approvals/search?formType={{ activeFormType }}&amp;approverId={{ activeApproverId }}
                </span>
            </form>
        </div>

        <!-- ================= APPROVAL QUEUE & LIST VIEW ================= -->
        <div v-if="!isReviewOpen">
            <!-- Search Filter Bar (server-side) -->
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-4 mb-6">
                <form @submit.prevent="applySearchFilter" class="flex flex-wrap items-end gap-4">
                    <div class="w-full sm:w-72">
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">
                            Form No
                        </label>
                        <input type="text"
                               v-model.trim="searchFormNo"
                               placeholder="Search by Form No..."
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white text-sm font-mono focus:ring-2 focus:ring-indigo-500 outline-none">
                    </div>

                    <div class="flex items-center gap-2">
                        <button type="submit"
                                class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-medium shadow-sm transition">
                            Search
                        </button>
                        <button type="button"
                                @click="resetSearchFilter"
                                :disabled="!searchFormNo && !appliedFormNo"
                                class="px-4 py-2 bg-gray-100 hover:bg-gray-200 disabled:opacity-50 disabled:cursor-not-allowed text-gray-700 rounded-lg text-sm font-medium transition">
                            Reset
                        </button>
                    </div>
                </form>
            </div>

            <!-- Goods Received Approval Table Panel with Pagination -->
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden flex flex-col justify-between">
                <div>
                    <!-- Panel Header -->
                    <div class="p-4 border-b border-gray-100 bg-gray-50 flex flex-wrap justify-between items-center gap-3">
                        <h2 class="font-semibold text-gray-800">Goods Received Notes for Approval</h2>
                        <div class="flex items-center gap-2">
                            <span v-if="appliedFormNo"
                                  class="text-xs font-medium px-2.5 py-1 bg-amber-100 text-amber-800 rounded-full">
                                Filter: "{{ appliedFormNo }}"
                            </span>
                            <span class="text-xs font-medium px-2.5 py-1 bg-indigo-100 text-indigo-800 rounded-full">
                                Total: {{ totalCount }}
                            </span>
                        </div>
                    </div>

                    <div class="overflow-x-auto">
                        <table class="w-full text-left border-collapse text-sm">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-200 text-gray-500 font-medium">
                                    <th class="p-3 pl-4">Form No</th>
                                    <th class="p-3">Total Qty</th>
                                    <th class="p-3">Total Amount</th>
                                    <th class="p-3">Current Approval status</th>
                                    <th class="p-3 pr-4 text-right">Action</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-if="approvalOrders.length === 0">
                                    <td colspan="5" class="text-center py-12 text-gray-400">
                                        <span v-if="appliedFormNo">No goods received notes match "{{ appliedFormNo }}".</span>
                                        <span v-else>No goods received notes found for approval.</span>
                                    </td>
                                </tr>
                                <tr v-for="grn in approvalOrders"
                                    :key="grn.id"
                                    class="hover:bg-gray-50 transition">
                                    <td class="p-3 pl-4 font-mono font-medium text-indigo-600">
                                        {{ grn.formNo || grn.grnNo || '-' }}
                                    </td>
                                    <td class="p-3 text-gray-600 font-mono">
                                        {{ Number(grn.totalQty || 0).toFixed(2) }}
                                    </td>
                                    <td class="p-3 text-gray-900 font-semibold font-mono">
                                        MMK {{ formatMoney(grn.totalAmount ?? grn.grandTotal) }}
                                    </td>
                                    <td class="p-3">
                                        <span class="px-2.5 py-1 text-xs font-semibold rounded-full"
                                              :class="getApprovalBadgeClass(grn.approvalStatus)">
                                            {{ getApprovalStatusLabel(grn.approvalStatus, grn.currentLevel) }}
                                        </span>
                                    </td>
                                    <td class="p-3 pr-4 text-right">
                                        <button type="button"
                                                @click="openReviewForm(grn)"
                                                class="text-xs bg-indigo-50 hover:bg-indigo-100 text-indigo-600 font-medium px-3 py-1.5 rounded-md transition border border-indigo-200">
                                            ✍️ Review &amp; Sign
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

        <!-- ================= DEDICATED APPROVAL REVIEW FORM VIEW ================= -->
        <div v-if="isReviewOpen && reviewForm.id" class="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
            <div class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-3 mb-6 pb-4 border-b border-gray-200">
                <div class="flex items-center gap-3">
                    <h2 class="text-xl font-bold text-gray-900">
                        Review &amp; Sign — <span class="font-mono text-indigo-600">{{ reviewForm.formNo || reviewForm.grnNo }}</span>
                    </h2>
                    <span class="px-2.5 py-1 text-xs font-semibold rounded-full"
                          :class="getApprovalBadgeClass(reviewForm.approvalStatus)">
                        {{ getApprovalStatusLabel(reviewForm.approvalStatus, reviewForm.currentLevel) }}
                    </span>
                </div>
                <button type="button" @click="closeReviewForm" class="text-sm text-gray-500 hover:text-gray-700">
                    ✕ Cancel
                </button>
            </div>

            <form @submit.prevent="submitApprovalDecision" class="space-y-6">
                <!-- Read-Only Goods Received Card (Matches PO Card Layout) -->
                <div class="bg-gray-50/70 p-6 rounded-2xl border border-gray-200 space-y-5">
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                            <label class="block text-sm font-medium text-gray-800 mb-2">
                                GRN No
                            </label>
                            <div class="w-full px-4 py-2.5 rounded-xl border border-gray-200 bg-gray-100/80 text-sm font-mono font-medium text-gray-800 select-text">
                                {{ reviewForm.grnNo || reviewForm.formNo || '-' }}
                            </div>
                        </div>

                        <div>
                            <label class="block text-sm font-medium text-gray-800 mb-2">
                                Business Location
                            </label>
                            <div class="w-full px-4 py-2.5 rounded-xl border border-gray-200 bg-gray-100/80 text-sm text-gray-800 select-text">
                                {{ reviewBusinessLocationName }}
                            </div>
                        </div>
                    </div>

                    <!-- Reference Entity Attributes -->
                    <div v-if="reviewForm.referenceEntityAttributes.length > 0"
                         class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div v-for="(attr, idx) in reviewForm.referenceEntityAttributes"
                             :key="attr.key || idx">
                            <label class="block text-sm font-medium text-gray-800 mb-2">
                                {{ attr.key }}
                            </label>
                            <div class="w-full px-4 py-2.5 rounded-xl border border-gray-200 bg-gray-100/80 text-sm text-gray-800 select-text">
                                {{ formatAttributeValue(attr.value, attr.key) }}
                            </div>
                        </div>
                    </div>

                    <div v-else class="text-sm text-gray-400">
                        No additional reference attributes available.
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-800 mb-2">
                            Remark
                        </label>
                        <div class="min-h-[5.5rem] w-full px-4 py-3 rounded-xl border border-gray-200 bg-gray-100/80 text-sm text-gray-800 whitespace-pre-line break-words select-text">
                            {{ reviewForm.remark || '-' }}
                        </div>
                    </div>
                </div>

                <!-- Item List Section (Read-Only) -->
                <div>
                    <div class="flex items-center justify-between mb-3">
                        <div class="flex items-center gap-2">
                            <h3 class="text-md font-semibold text-gray-800">Goods Received Items</h3>
                            <span class="text-xs font-medium px-2 py-0.5 rounded-full bg-gray-100 text-gray-600">
                                {{ reviewForm.itemList.length }} {{ reviewForm.itemList.length === 1 ? 'item' : 'items' }}
                            </span>
                        </div>
                    </div>

                    <div class="border border-gray-200 rounded-xl overflow-hidden">
                        <table class="w-full text-left border-collapse text-sm">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-200 text-gray-500 font-medium">
                                    <th class="p-3 pl-4 w-12">No</th>
                                    <th class="p-3">Item</th>
                                    <th class="p-3 w-28">Unit</th>
                                    <th class="p-3 w-36">Price (MMK)</th>
                                    <th class="p-3 w-32">Quantity</th>
                                    <th class="p-3 w-32">Discount</th>
                                    <th class="p-3 w-40">Total Amount</th>
                                    <th class="p-3 w-52">Remark</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-if="reviewForm.itemList.length === 0">
                                    <td colspan="8" class="text-center py-8 text-gray-400">
                                        No items on this goods received note.
                                    </td>
                                </tr>
                                <tr v-for="(row, idx) in reviewForm.itemList"
                                    :key="row.id || row.itemId || idx"
                                    class="hover:bg-gray-50">
                                    <td class="p-3 pl-4 font-mono text-xs text-gray-500">{{ idx + 1 }}</td>
                                    <td class="p-3">
                                        <div class="flex flex-col sm:flex-row sm:items-center gap-1.5">
                                            <span class="font-medium text-gray-900">{{ row.itemName || ('Item #' + row.itemId) }}</span>
                                            <span class="inline-flex items-center px-2 py-0.5 rounded text-xs font-mono font-medium bg-gray-100 text-gray-700 w-fit">
                                                {{ row.itemCode || '-' }}
                                            </span>
                                        </div>
                                    </td>
                                    <td class="p-3 text-gray-700">{{ getUnitName(row) }}</td>
                                    <td class="p-3 font-mono text-gray-800">{{ formatMoney(row.price) }}</td>
                                    <td class="p-3 font-mono text-gray-800">{{ Number(row.qty || 0).toFixed(2) }}</td>
                                    <td class="p-3 font-mono text-gray-600">{{ row.discountRate || '-' }}</td>
                                    <td class="p-3 font-mono font-semibold text-gray-900 whitespace-nowrap">
                                        MMK {{ formatMoney(calculateRowTotal(row)) }}
                                    </td>
                                    <td class="p-3 text-xs text-gray-600">{{ row.remark || '-' }}</td>
                                </tr>
                            </tbody>
                        </table>
                    </div>

                    <!-- Grand Totals Summary Box -->
                    <div class="mt-4 flex justify-end">
                        <div class="bg-gray-50 p-4 rounded-xl border border-gray-200 w-80 space-y-2 text-sm">
                            <div class="flex justify-between text-gray-600">
                                <span>Total Quantity:</span>
                                <span class="font-mono font-medium">{{ computedTotalQty.toFixed(2) }}</span>
                            </div>
                            <div class="flex justify-between text-gray-600">
                                <span>Subtotal:</span>
                                <span class="font-mono font-medium">MMK {{ formatMoney(computedSubTotal) }}</span>
                            </div>
                            <div class="flex justify-between text-gray-600">
                                <span>Discount:</span>
                                <span class="font-mono font-medium text-red-500">− MMK {{ formatMoney(computedDiscountAmount) }}</span>
                            </div>
                            <div class="flex justify-between text-gray-900 font-bold text-base border-t border-gray-200 pt-2">
                                <span>Grand Total:</span>
                                <span class="font-mono text-indigo-600">MMK {{ formatMoney(computedGrandTotal) }}</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Vertically Stacked Approval Workflow Cards -->
                <div class="space-y-4">
                    <div v-for="(step, index) in reviewForm.approvalSteps"
                         :key="step.level || (index + 1)"
                         class="bg-gray-50 p-4 rounded-xl border transition"
                         :class="isEditableStep(step)
                             ? 'border-indigo-300 bg-indigo-50/30'
                             : 'border-gray-200'">
                        <div class="flex flex-wrap items-center justify-between gap-2 mb-3 pb-2 border-b border-gray-200">
                            <div>
                                <h3 class="text-md font-semibold text-gray-800">
                                    Approval Workflow — Level {{ step.level || (index + 1) }}
                                </h3>
                                <p class="text-xs text-gray-500">
                                    Assigned Approver: <span class="font-medium text-gray-700">{{ step.approverName || ('User #' + step.userId) }}</span>
                                </p>
                            </div>
                            <span class="text-xs font-semibold px-2.5 py-0.5 rounded-full"
                                  :class="getStepBadgeClass(step.status)">
                                {{ getStepStatusLabel(step.status) }}
                            </span>
                        </div>

                        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <div>
                                <label class="block text-sm font-medium text-gray-700 mb-1">
                                    Approval Decision *
                                </label>
                                <select v-model.number="step.decision"
                                        :disabled="!isEditableStep(step)"
                                        :required="isEditableStep(step)"
                                        class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white disabled:bg-gray-100 disabled:text-gray-600 text-sm focus:ring-2 focus:ring-indigo-500 outline-none transition">
                                    <option :value="null" disabled>Select Decision</option>
                                    <option :value="1">Approve (1)</option>
                                    <option :value="2">Reject (2)</option>
                                </select>
                                <p class="mt-1 text-xs text-gray-500">
                                    1 = Approve, 2 = Reject for Level {{ step.level || (index + 1) }}.
                                </p>
                            </div>

                            <div>
                                <label class="block text-sm font-medium text-gray-700 mb-1">
                                    Remark
                                </label>
                                <textarea v-model="step.remark"
                                          :disabled="!isEditableStep(step)"
                                          rows="2"
                                          placeholder="Enter approval or rejection remark..."
                                          class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-white disabled:bg-gray-100 disabled:text-gray-600 text-sm focus:ring-2 focus:ring-indigo-500 outline-none transition"></textarea>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Form Actions -->
                <div class="flex items-center space-x-3 pt-4 border-t border-gray-200">
                    <button v-if="hasActiveEditableStep"
                            type="submit"
                            :disabled="isSubmitting"
                            class="bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white font-medium py-2.5 px-6 rounded-lg shadow-sm transition">
                        {{ isSubmitting ? 'Submitting...' : 'Submit Decision' }}
                    </button>
                    <button type="button"
                            @click="closeReviewForm"
                            class="bg-gray-200 hover:bg-gray-300 text-gray-700 font-medium py-2.5 px-6 rounded-lg transition">
                        {{ hasActiveEditableStep ? 'Cancel' : 'Back to List' }}
                    </button>
                </div>
            </form>
        </div>

    </div>
    `,
    data() {
        return {
            testFormType: this.formType,
            testApproverId: this.approverId,
            overrideFormType: null,
            overrideApproverId: null,

            // Currently visible page (from server)
            approvalOrders: [],

            // Form No filter — `searchFormNo` is the input, `appliedFormNo` is what was sent to the server
            searchFormNo: '',
            appliedFormNo: '',

            // Business location lookup (fetched on each Review click)
            businessLocationsList: [],
            availableUnits: [
                { id: 1, name: 'kg' },
                { id: 2, name: 'pcs' },
                { id: 3, name: 'pkt' }
            ],
            totalCount: 0,
            currentPage: 0,
            pageSize: 10,
            totalPages: 1,
            isReviewOpen: false,
            isSubmitting: false,
            selectedOrder: null,
            reviewForm: {
                id: null,
                formId: null,
                formType: null,
                formNo: '',
                grnNo: '',
                businessLocationId: null,
                discountRate: null,
                currentLevel: 1,
                totalLevels: 1,
                approvalStatus: 'PENDING',
                remark: '-',
                referenceEntityAttributes: [],
                itemList: [],
                approvalSteps: []
            },
            backendUrl: 'http://localhost:8081/api/v1/goods-receiveds',
            approvalSearchUrl: 'http://localhost:8081/api/v1/approvals/search',
            reviewFormApprovalUrl: 'http://localhost:8081/api/v1/approvals/review-form-approval',
            businessLocationUrl: 'http://localhost:8081/api/v1/business-locations'
        };
    },
    computed: {
        activeFormType() {
            return this.overrideFormType ?? this.formType;
        },
        activeApproverId() {
            return this.overrideApproverId ?? this.approverId;
        },
        startItemIndex() {
            return this.totalCount === 0 ? 0 : (this.currentPage * this.pageSize) + 1;
        },
        endItemIndex() {
            return Math.min((this.currentPage + 1) * this.pageSize, this.totalCount);
        },
        computedTotalQty() {
            return this.reviewForm.itemList.reduce((sum, row) => sum + (Number(row.qty) || 0), 0);
        },
        computedSubTotal() {
            return this.reviewForm.itemList.reduce((sum, row) => sum + this.calculateRowTotal(row), 0);
        },
        computedDiscountAmount() {
            return this.parseDiscountInput(this.reviewForm.discountRate, this.computedSubTotal);
        },
        computedGrandTotal() {
            return Math.max(
                0,
                Math.round((this.computedSubTotal - this.computedDiscountAmount) * 100) / 100
            );
        },
        hasActiveEditableStep() {
            return this.reviewForm.approvalSteps.some(step => this.isEditableStep(step));
        },
        /**
         * Resolves reviewForm.businessLocationId against businessLocationsList.
         * Renders "<code> - <name>" when both are present, falls back to name/code,
         * or "-" when the id can't be resolved.
         */
        reviewBusinessLocationName() {
            if (this.reviewForm.businessLocationId === null || this.reviewForm.businessLocationId === undefined) {
                return '-';
            }
            const loc = this.businessLocationsList.find(
                l => Number(l.id) === Number(this.reviewForm.businessLocationId)
            );
            if (!loc) return `Location #${this.reviewForm.businessLocationId}`;
            if (loc.code && loc.name) return `${loc.code} - ${loc.name}`;
            return loc.name || loc.code || `Location #${loc.id}`;
        }
    },
    watch: {
        formType(val) {
            this.overrideFormType = null;
            this.testFormType = val;
            this.currentPage = 0;
            this.searchGoodsReceivedForApproval();
        },
        approverId(val) {
            this.overrideApproverId = null;
            this.testApproverId = val;
            this.currentPage = 0;
            this.searchGoodsReceivedForApproval();
        }
        // NOTE: No watcher on `searchFormNo` — filter is applied explicitly via the Search button.
    },
    mounted() {
        this.searchGoodsReceivedForApproval();
    },
    methods: {
        applyTestParams() {
            const parsedFormType = Number(this.testFormType);
            const parsedApproverId = Number(this.testApproverId);
            this.overrideFormType = Number.isFinite(parsedFormType) && parsedFormType > 0 ? parsedFormType : this.formType;
            this.overrideApproverId = Number.isFinite(parsedApproverId) && parsedApproverId > 0 ? parsedApproverId : this.approverId;
            this.currentPage = 0;
            if (this.isReviewOpen && this.selectedOrder) {
                this.openReviewForm(this.selectedOrder);
            } else {
                this.searchGoodsReceivedForApproval();
            }
        },

        /** Commits `searchFormNo` → `appliedFormNo`, resets to page 1, refetches from server. */
        applySearchFilter() {
            this.appliedFormNo = (this.searchFormNo || '').trim();
            this.currentPage = 0;
            this.searchGoodsReceivedForApproval();
        },

        /** Clears the applied filter and refetches the full (unfiltered) list from page 1. */
        resetSearchFilter() {
            this.searchFormNo = '';
            this.appliedFormNo = '';
            this.currentPage = 0;
            this.searchGoodsReceivedForApproval();
        },

        buildApprovalSearchUrl() {
            const url = new URL(this.approvalSearchUrl);
            // url.searchParams.set('formType', String(this.activeFormType));
            // url.searchParams.set('approverId', String(this.activeApproverId));
            return url.toString();
        },

        /**
         * POST /api/v1/business-locations/search
         * Response DTO: { id, code, name }
         * Called every time the Review button is clicked.
         */
        async fetchBusinessLocations() {
            try {
                const response = await fetch(`${this.businessLocationUrl}/search`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ page: 0, pageSize: 100 })
                });

                const result = await response.json();
                if (!response.ok && result?.code !== 91) {
                    console.error('Failed to fetch business locations:', result?.message);
                    return;
                }

                if (Array.isArray(result.data)) {
                    this.businessLocationsList = result.data;
                } else if (result.data && Array.isArray(result.data.list)) {
                    this.businessLocationsList = result.data.list;
                } else if (Array.isArray(result.list)) {
                    this.businessLocationsList = result.list;
                } else {
                    this.businessLocationsList = [];
                }
            } catch (error) {
                console.error('Failed to fetch business locations:', error);
                this.businessLocationsList = [];
            }
        },

        isApprovedValue(val) {
            return val === 1 || val === '1' || val === 'APPROVED';
        },

        isRejectedValue(val) {
            return val === 2 || val === '2' || val === 'REJECTED';
        },

        isDateField(key, val) {
            const normalizedKey = String(key || '').toLowerCase();
            if (normalizedKey.includes('date') || normalizedKey.endsWith('at') || normalizedKey.endsWith('time')) {
                return true;
            }
            if (Array.isArray(val) && val.length >= 3 && val.length <= 7 && val.every(n => Number.isInteger(Number(n)))) {
                const year = Number(val[0]);
                const month = Number(val[1]);
                const day = Number(val[2]);
                return year >= 1900 && year <= 2200 && month >= 1 && month <= 12 && day >= 1 && day <= 31;
            }
            return false;
        },

        formatDateValue(raw) {
            if (raw === null || raw === undefined || raw === '') return '-';

            let year, month, day;

            if (raw instanceof Date) {
                if (Number.isNaN(raw.getTime())) return '-';
                year = raw.getFullYear();
                month = raw.getMonth() + 1;
                day = raw.getDate();
            } else if (Array.isArray(raw)) {
                if (raw.length < 3) return '-';
                year = Number(raw[0]);
                month = Number(raw[1]);
                day = Number(raw[2]);
            } else if (typeof raw === 'string') {
                const trimmed = raw.trim();
                if (!trimmed) return '-';

                // Fast-path: already in MM/DD/YYYY — return as-is (aligned with PO view)
                if (/^\d{2}\/\d{2}\/\d{4}$/.test(trimmed)) {
                    return trimmed;
                }

                const commaParts = trimmed.split(',').map(p => p.trim());
                if (commaParts.length >= 3 && commaParts.every(p => /^-?\d+$/.test(p))) {
                    year = Number(commaParts[0]);
                    month = Number(commaParts[1]);
                    day = Number(commaParts[2]);
                } else {
                    const isoMatch = trimmed.match(/^(\d{4})[-/](\d{1,2})[-/](\d{1,2})/);
                    if (isoMatch) {
                        year = Number(isoMatch[1]);
                        month = Number(isoMatch[2]);
                        day = Number(isoMatch[3]);
                    } else {
                        const parsed = new Date(trimmed);
                        if (Number.isNaN(parsed.getTime())) return trimmed;
                        year = parsed.getFullYear();
                        month = parsed.getMonth() + 1;
                        day = parsed.getDate();
                    }
                }
            } else {
                return String(raw);
            }

            if (
                !Number.isInteger(year) ||
                !Number.isInteger(month) ||
                !Number.isInteger(day) ||
                month < 1 ||
                month > 12 ||
                day < 1 ||
                day > 31
            ) {
                return String(raw);
            }

            const mm = String(month).padStart(2, '0');
            const dd = String(day).padStart(2, '0');
            return `${mm}/${dd}/${year}`;
        },

        normalizeAttributes(rawAttrs) {
            if (!rawAttrs) return [];
            if (Array.isArray(rawAttrs)) {
                return rawAttrs
                    .filter(attr => attr && (attr.key != null || attr.name != null || attr.label != null))
                    .map(attr => ({
                        key: attr.key ?? attr.name ?? attr.label,
                        value: attr.value ?? attr.val ?? ''
                    }));
            }
            if (typeof rawAttrs === 'object') {
                return Object.entries(rawAttrs).map(([key, value]) => ({
                    key,
                    value
                }));
            }
            return [];
        },

        formatAttributeValue(val, key = '') {
            if (val === null || val === undefined || val === '') return '-';
            if (this.isDateField(key, val)) {
                return this.formatDateValue(val);
            }
            if (Array.isArray(val)) {
                return val.length ? val.map(v => this.formatAttributeValue(v)).join(', ') : '-';
            }
            if (typeof val === 'object') {
                return JSON.stringify(val);
            }
            return String(val);
        },

        deriveApprovalState(item) {
            const reviews = Array.isArray(item.approvalReviewList)
                ? item.approvalReviewList.slice().sort((a, b) => Number(a.level || 0) - Number(b.level || 0))
                : [];

            if (reviews.length === 0) {
                return {
                    currentLevel: 1,
                    totalLevels: 1,
                    approvalStatus: item.approvalStatus ?? 'PENDING',
                    reviews: []
                };
            }

            const rejected = reviews.find(r => this.isRejectedValue(r.approvalStatus));
            if (rejected) {
                return {
                    currentLevel: Number(rejected.level || 1),
                    totalLevels: reviews.length,
                    approvalStatus: 2,
                    reviews
                };
            }

            const allApproved = reviews.every(r => this.isApprovedValue(r.approvalStatus));
            if (allApproved) {
                return {
                    currentLevel: Number(reviews[reviews.length - 1].level || reviews.length),
                    totalLevels: reviews.length,
                    approvalStatus: 1,
                    reviews
                };
            }

            const nextPending = reviews.find(
                r => !this.isApprovedValue(r.approvalStatus) && !this.isRejectedValue(r.approvalStatus)
            );
            return {
                currentLevel: Number((nextPending && nextPending.level) || 1),
                totalLevels: reviews.length,
                approvalStatus: 'PENDING',
                reviews
            };
        },

        async fetchOrderSummary(formId) {
            if (!formId) return null;
            try {
                const response = await fetch(`${this.backendUrl}/${formId}`, {
                    method: 'GET',
                    headers: { 'Content-Type': 'application/json' }
                });
                if (!response.ok) return null;
                const result = await response.json();
                return result.data || result || null;
            } catch (error) {
                console.error(`Failed to fetch goods received #${formId}:`, error);
                return null;
            }
        },

        async searchGoodsReceivedForApproval() {
            try {
                const response = await fetch(this.buildApprovalSearchUrl(), {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        approverId: this.activeApproverId,
                        formType: this.activeFormType,
                        formSubmitted: true,
                        // Server-side filter + pagination
                        formNo: this.appliedFormNo || null,
                        page: this.currentPage,
                        pageSize: this.pageSize
                    })
                });

                const result = await response.json();
                if (!response.ok) return;

                // ---- Parse list & total from any common response shape ----
                const payload = result?.data ?? result;

                let rawList = [];
                if (Array.isArray(payload)) {
                    rawList = payload;
                } else if (Array.isArray(payload?.content)) {
                    rawList = payload.content;        // Spring Page
                } else if (Array.isArray(payload?.list)) {
                    rawList = payload.list;           // custom DTO
                } else if (Array.isArray(payload?.records)) {
                    rawList = payload.records;        // MyBatis-Plus style
                }

                const serverTotal =
                    payload?.totalElements ??          // Spring Page
                    payload?.totalCount ??             // custom
                    payload?.total ??                  // MyBatis-Plus / generic
                    result?.totalCount ??
                    result?.total ??
                    rawList.length;

                const serverTotalPages =
                    payload?.totalPages ??             // Spring Page
                    Math.max(1, Math.ceil(Number(serverTotal) / this.pageSize));

                // If the server says we've over-shot (e.g., filter narrowed results while on page 3), go back one page.
                if (this.currentPage >= serverTotalPages && this.currentPage > 0) {
                    this.currentPage = Math.max(0, serverTotalPages - 1);
                    return this.searchGoodsReceivedForApproval();
                }

                // ---- Enrich each row with computed totals ----
                const enrichedRows = await Promise.all(
                    rawList.map(async (item) => {
                        const targetFormId = item.formId ?? item.id;
                        const grnDetail = await this.fetchOrderSummary(targetFormId);
                        const approvalState = this.deriveApprovalState(item);

                        const items = Array.isArray(grnDetail?.itemList) ? grnDetail.itemList : [];
                        const computedQty = items.reduce((sum, row) => sum + (Number(row.qty) || 0), 0);
                        const subTotal = items.reduce((sum, row) => sum + this.calculateRowTotal(row), 0);
                        const discountAmt = this.parseDiscountInput(grnDetail?.discountRate, subTotal);
                        const computedAmt = Math.max(0, Math.round((subTotal - discountAmt) * 100) / 100);

                        const attrs = this.normalizeAttributes(
                            grnDetail?.referenceEntityAttributes ?? item.referenceEntityAttributes
                        );

                        return {
                            id: targetFormId,
                            approvalId: item.id,
                            formId: targetFormId,
                            formType: item.formType ?? this.activeFormType,
                            formNo: item.formNo || grnDetail?.grnNo || grnDetail?.formNo || null,
                            grnNo: item.formNo || grnDetail?.grnNo || '-',
                            totalQty: grnDetail?.totalQty ?? computedQty,
                            totalAmount: grnDetail?.totalAmount ?? grnDetail?.grandTotal ?? computedAmt,
                            currentLevel: approvalState.currentLevel,
                            totalLevels: approvalState.totalLevels,
                            approvalStatus: approvalState.approvalStatus,
                            approvalReviewList: approvalState.reviews,
                            referenceEntityAttributes: attrs,
                            detail: grnDetail
                        };
                    })
                );

                // ---- Fallback: if server ignores page/pageSize and returns everything, slice client-side ----
                const displayRows = enrichedRows.length > this.pageSize
                    ? enrichedRows.slice(
                        this.currentPage * this.pageSize,
                        (this.currentPage + 1) * this.pageSize
                    )
                    : enrichedRows;

                this.approvalOrders = displayRows;
                this.totalCount = Number(serverTotal) || enrichedRows.length;
                this.totalPages = Math.max(1, Number(serverTotalPages) || 1);
            } catch (error) {
                console.error('Failed to search goods received notes for approval:', error);
            }
        },

        async openReviewForm(grn) {
            if (!grn) return;
            this.selectedOrder = grn;
            const targetId = grn.formId ?? grn.id;

            try {
                // Fetch the GRN detail + the business-locations list in parallel.
                const [detailFromApi] = await Promise.all([
                    this.fetchOrderSummary(targetId),
                    this.fetchBusinessLocations()
                ]);

                const detail = detailFromApi
                    ? { ...grn, ...(grn.detail || {}), ...detailFromApi }
                    : { ...grn, ...(grn.detail || {}) };

                const rawSteps = detail.approvalReviewList?.length
                    ? detail.approvalReviewList
                    : (detail.approvalSteps || detail.approvers || detail.approvalUserList || []);

                const sortedSteps = rawSteps
                    .slice()
                    .sort((a, b) => Number(a.level ?? a.approverLevel ?? 0) - Number(b.level ?? b.approverLevel ?? 0))
                    .map((s, idx) => {
                        const lvl = Number(s.level ?? s.approverLevel ?? (idx + 1));
                        const rawStatus = s.approvalStatus ?? s.status;
                        const status = rawStatus ?? (lvl === (detail.currentLevel || 1) ? 'PENDING' : 'WAITING');
                        let decision = null;
                        if (this.isApprovedValue(rawStatus)) {
                            decision = 1;
                        } else if (this.isRejectedValue(rawStatus)) {
                            decision = 2;
                        } else if (status === 'PENDING' || Number(lvl) === Number(detail.currentLevel || 1)) {
                            decision = 1;
                        }

                        return {
                            id: s.id ?? null,
                            level: lvl,
                            userId: s.approverId ?? s.userId ?? this.activeApproverId,
                            approverName: s.approverName || s.userName || `User #${s.approverId ?? s.userId ?? ''}`,
                            status,
                            decision,
                            remark: s.remark || ''
                        };
                    });

                const attrs = this.normalizeAttributes(
                    detail.referenceEntityAttributes ?? grn.referenceEntityAttributes
                );

                this.reviewForm = {
                    id: targetId,
                    formId: targetId,
                    formType: Number(this.activeFormType ?? grn.formType ?? detail.formType),
                    formNo: grn.formNo || detail.formNo || detail.grnNo || '-',
                    grnNo: grn.formNo || detail.grnNo || '-',
                    // Bound from the GRN detail response
                    businessLocationId: detail.businessLocationId ?? null,
                    discountRate: detail.discountRate ?? null,
                    currentLevel: Number(detail.currentLevel || 1),
                    totalLevels: Number(detail.totalLevels || sortedSteps.length || 1),
                    approvalStatus: detail.approvalStatus ?? 'PENDING',
                    remark: detail.remark ?? grn.remark ?? '-',
                    referenceEntityAttributes: attrs,
                    itemList: detail.itemList || [],
                    approvalSteps: sortedSteps
                };

                this.isReviewOpen = true;
            } catch (error) {
                console.error('Failed to load goods received detail for review:', error);
            }
        },

        closeReviewForm() {
            this.isReviewOpen = false;
            this.selectedOrder = null;
        },

        isEditableStep(step) {
            if (!step) return false;
            if (this.isApprovedValue(this.reviewForm.approvalStatus) || this.isRejectedValue(this.reviewForm.approvalStatus)) {
                return false;
            }
            return step.status === 'PENDING' || Number(step.level) === Number(this.reviewForm.currentLevel);
        },

        async submitApprovalDecision() {
            const activeStep = this.reviewForm.approvalSteps.find(step => this.isEditableStep(step));
            if (!activeStep) {
                this.$toast('No active approval level available to submit.', 'error');
                return;
            }
            const decisionInt = Number(activeStep.decision);
            if (decisionInt !== 1 && decisionInt !== 2) {
                this.$toast('Please select Approve (1) or Reject (2) for this level.', 'error');
                return;
            }

            this.isSubmitting = true;
            try {
                const payload = {
                    formId: Number(this.reviewForm.formId ?? this.reviewForm.id),
                    formType: Number(this.activeFormType ?? this.reviewForm.formType),
                    approvalStatus: decisionInt,
                    approverLevel: Number(activeStep.level),
                    approverId: Number(this.activeApproverId ?? activeStep.userId),
                    remark: (activeStep.remark || '').trim() || null
                };

                const response = await fetch(this.reviewFormApprovalUrl, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });
                const result = await response.json();

                if (response.ok) {
                    this.$toast(
                        `Level ${activeStep.level} ${decisionInt === 1 ? 'approved' : 'rejected'} successfully!`,
                        'success'
                    );
                    this.isReviewOpen = false;
                    this.selectedOrder = null;
                    await this.searchGoodsReceivedForApproval();
                } else {
                    this.$toast(result.message || 'Failed to submit approval decision', 'error');
                }
            } catch (error) {
                console.error('Failed to submit approval decision:', error);
                this.$toast('Error submitting approval decision', 'error');
            } finally {
                this.isSubmitting = false;
            }
        },

        changePage(direction) {
            this.currentPage += direction;
            // Re-query the server for the new page (no client-side slicing for the primary path)
            this.searchGoodsReceivedForApproval();
        },

        getUnitName(row) {
            if (row.unitName) return row.unitName;
            const found = this.availableUnits.find(u => Number(u.id) === Number(row.unitId));
            return found ? found.name : '-';
        },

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
            if (amount > base) amount = base;
            return Math.round(amount * 100) / 100;
        },

        calculateRowTotal(row) {
            const price = Number(row.price) || 0;
            const qty = Number(row.qty) || 0;
            const base = price * qty;
            const discountAmount = this.parseDiscountInput(row.discountRate, base);
            return Math.max(0, Math.round((base - discountAmount) * 100) / 100);
        },

        getApprovalStatusLabel(status, level) {
            if (this.isApprovedValue(status)) return 'Approved';
            if (this.isRejectedValue(status)) return 'Rejected';
            return `Pending L${level || 1}`;
        },

        getStepStatusLabel(status) {
            if (this.isApprovedValue(status)) return 'APPROVED (1)';
            if (this.isRejectedValue(status)) return 'REJECTED (2)';
            return status || 'PENDING';
        },

        getApprovalBadgeClass(status) {
            if (this.isApprovedValue(status)) return 'bg-green-100 text-green-800';
            if (this.isRejectedValue(status)) return 'bg-red-100 text-red-800';
            return 'bg-amber-100 text-amber-800';
        },

        getStepBadgeClass(status) {
            if (this.isApprovedValue(status)) return 'bg-green-100 text-green-800';
            if (this.isRejectedValue(status)) return 'bg-red-100 text-red-800';
            if (status === 'PENDING') return 'bg-amber-100 text-amber-800';
            return 'bg-gray-200 text-gray-600';
        },

        formatMoney(val) {
            return Number(val || 0).toLocaleString('en-US', {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            });
        }
    }
};