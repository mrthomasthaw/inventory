const StockBalanceView = {
    template: `
    <div class="max-w-7xl mx-auto p-6">
        
        <!-- Header -->
        <header class="flex justify-between items-center mb-6 pb-4 border-b border-gray-200">
            <div>
                <h1 class="text-2xl font-bold text-gray-900">Stock Balance Management</h1>
                <p class="text-sm text-gray-500">Inventory System — Inventory</p>
            </div>
            <button @click="searchStockBalance" class="px-4 py-2 bg-white border border-gray-300 rounded-lg shadow-sm text-sm font-medium text-gray-700 hover:bg-gray-50 transition">
                🔄 Refresh
            </button>
        </header>

        <!-- Search & Filter Card -->
        <div class="bg-white p-5 rounded-xl shadow-sm border border-gray-200 mb-6">
            <form @submit.prevent="handleSearch" class="grid grid-cols-1 md:grid-cols-5 gap-4 items-end">
                <div>
                    <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Item Code</label>
                    <input type="text" v-model="searchQuery.itemCode" placeholder="Search code..."
                           class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none">
                </div>
                <div>
                    <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Item Name</label>
                    <input type="text" v-model="searchQuery.itemName" placeholder="Search name..."
                           class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none">
                </div>
                <div>
                    <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Business Location</label>
                    <select v-model="searchQuery.businessLocationId"
                            class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-indigo-500 outline-none">
                        <option value="">All Business Location</option>
                        <option v-for="loc in businessLocations" :key="loc.id" :value="loc.id">{{ loc.name }}</option>
                    </select>
                </div>
                
                <div class="flex space-x-2">
                    <button type="submit" class="flex-1 bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-2 px-4 rounded-lg text-sm transition shadow-sm">
                        Search
                    </button>
                    <button type="button" @click="resetSearch" class="bg-gray-100 hover:bg-gray-200 text-gray-700 font-medium py-2 px-3 rounded-lg text-sm transition">
                        Reset
                    </button>
                </div>
            </form>
        </div>

                    <!-- Table Panel with Pagination -->
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden flex flex-col justify-between">
                <div>
                    <div class="p-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                        <h2 class="font-semibold text-gray-800">Stock Balance List</h2>
                        <span class="text-xs font-medium px-2.5 py-1 bg-indigo-100 text-indigo-800 rounded-full">
                            Total: {{ totalCount }}
                        </span>
                    </div>

                    <div class="overflow-x-auto">
                        <table class="w-full text-left border-collapse text-sm">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-200 text-gray-500 font-medium">
                                    <th class="p-3 pl-4">No</th>
                                    <th class="p-3 pl-4">Item Code</th>
                                    <th class="p-3">Item Name</th>
                                    <th class="p-3">Business Location</th>
                                    <th class="p-3">Available Qty</th>
                                    <th class="p-3">Pending Qty</th>
                                    <th class="p-3 pr-4 text-right">Total Qty</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-if="stockBalances.length === 0">
                                    <td colspan="5" class="text-center py-12 text-gray-400">
                                        No stock balance found.
                                    </td>
                                </tr>
                                <tr v-for="(stockBalance, index) in stockBalances" :key="stockBalance.id" class="hover:bg-gray-50 transition">
                                    <td class="p-3 pl-4 font-mono text-xs text-gray-500">{{ (currentPage * pageSize) + index + 1 }}</td>
                                    <td class="p-3 pl-4 font-mono font-medium text-indigo-600">{{ stockBalance.itemCode }}</td>
                                    <td class="p-3 text-gray-900 font-medium">{{ stockBalance.itemName }}</td>
                                    <td class="p-3 text-gray-500 truncate max-w-xs">{{ stockBalance.businessLocation || '-' }}</td>
                                    <td class="p-3 text-gray-900 font-medium">{{ stockBalance.availableQty }}</td>
                                    <td class="p-3 text-gray-900 font-medium">{{ stockBalance.pendingQty }}</td>
                                    <td class="p-3 text-gray-900 font-medium">{{ stockBalance.totalQty }}</td>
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
    `,
    data() {
        return {
            businessLocations: [],
            stockBalances: [],
            totalCount: 0,
            currentPage: 0,
            pageSize: 10,
            totalPages: 1,
            isEditing: false,
            searchQuery: {
                itemCode: '',
                itemName: '',
                businessLocationId: '',
                status: ''
            },
            backendUrl: 'http://localhost:8081/api/v1/stock-balances',
            businessLocation: 'http://localhost:8081/api/v1/business-locations'
        };
    },
    computed: {
        startItemIndex() {
            return this.totalCount === 0 ? 0 : (this.currentPage * this.pageSize) + 1;
        },
        endItemIndex() {
            return Math.min((this.currentPage + 1) * this.pageSize, this.totalCount);
        }
    },
    mounted() {
        this.fetchBusinessLocations();
        this.searchStockBalances();
    },
    methods: {
        async fetchBusinessLocations() {
            try {
                const response = await fetch(`${this.businessLocation}/search`, {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({})
                });
                const result = await response.json();
                if (response.ok || result.code === 91) {
                    this.businessLocations = result.data.list || [];
                }
            } catch (error) {
                console.error('Failed to fetch business location:', error);
            }
        },
        async searchStockBalances() {
            try {
                const payload = {
                    itemCode: this.searchQuery.itemCode || null,
                    itemName: this.searchQuery.itemName || null,
                    businessLocationId: this.searchQuery.businessLocationId || null,
                    status: this.searchQuery.status !== '' ? parseInt(this.searchQuery.status) : null,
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
                    this.stockBalances = pageResult.list || [];
                    this.totalCount = pageResult.totalCount || 0;
                    this.totalPages = Math.ceil(this.totalCount / this.pageSize) || 1;
                }
            } catch (error) {
                console.error('Failed to search stockBalances:', error);
            }
        },

        handleSearch() {
            this.currentPage = 0;
            this.searchStockBalances();
        },

        resetSearch() {
            this.searchQuery = { code: '', name: '', locationType: '', status: '' };
            this.currentPage = 0;
            this.searchStockBalances();
        },

        changePage(direction) {
            this.currentPage += direction;
            this.searchStockBalances();
        },
        formatDate(dateString) {
            if (!dateString) return '-';
            const date = new Date(dateString);
            return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        }
    }
};