class Solution {
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> bi) {
        // Add dummy groups
        for (int i = 0; i<n; i++) {
            if (group[i] == -1)
                group[i] = m++;
        }

        // Compute adjancency list for items and group
        Map<Integer,List<Integer>> adj = new HashMap<>();
        Map<Integer, List<Integer>> groupAdj = new HashMap<>();
        for (int v = 0; v<bi.size(); v++) {
            for (int u : bi.get(v)) {
                adj.computeIfAbsent(u, x -> new ArrayList<>()).add(v);
                if (group[u] != group[v]) {
                    groupAdj.computeIfAbsent(group[u], x -> new ArrayList<>()).add(group[v]);
                }
            }
        }

        // Create topo sort for items and group
        List<Integer> topoSort = new ArrayList<>();
        applyTopoSort(topoSort, n, adj);
        List<Integer> groupTopo = new ArrayList<>();
        applyTopoSort(groupTopo, m, groupAdj);

        // If we are unable to write topological sort, no solution
        if (topoSort.size() < n || groupTopo.size() < m) {
            return new int[]{};
        }

        // Add item to its group based on the topo sort
        Map<Integer, List<Integer>> resMap = new HashMap<>();
        for (int item : topoSort) {
            int itemGp = group[item];
            resMap.computeIfAbsent(itemGp, x -> new ArrayList<>()).add(item);
        }

        int[] res = new int[n];
        int i = 0;
        // Iterate over the group topo sort, in order to have correct ordering
        for (int gpOrder : groupTopo) {
            for (int item : resMap.getOrDefault(gpOrder, new ArrayList<>()))
                res[i++] = item;
        }
        return res;
    }

    // Kahn's algorithm using indegree
    private void applyTopoSort(List<Integer> res, int n, Map<Integer,List<Integer>> adj) {
        int[] indegree = new int[n];
        for (int u = 0; u<n; u++) {
            for (int v : adj.getOrDefault(u, new ArrayList<>())) {
                indegree[v]++;
            }
        }
        Queue<Integer> q = new LinkedList<>();
        for (int i = 0; i<n; i++) {
            if (indegree[i] == 0)
                q.offer(i);
        }
        while (!q.isEmpty()) {
            int u = q.poll();
            res.add(u);
            for (int v : adj.getOrDefault(u, new ArrayList<>())) {
                indegree[v]--;
                if (indegree[v] == 0) {
                    q.offer(v);
                }
            }
        }
    }
}