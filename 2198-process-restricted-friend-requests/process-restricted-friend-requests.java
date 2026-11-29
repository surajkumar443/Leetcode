class Solution {
    public boolean[] friendRequests(int n, int[][] restrictions, int[][] requests) {
        List<HashSet<Integer>> map = new ArrayList<>();

        for(int i = 0 ; i < n ; i++) {
            map.add(new HashSet<>());
        }

        // Build restriction sets
        for(int[] r : restrictions) {
            int x = r[0];
            int y = r[1];

            map.get(x).add(y);
            map.get(y).add(x);
        }

        DSU set = new DSU(n, map);

        boolean[] out = new boolean[requests.length];

        for(int i = 0 ; i < requests.length ; i++) {
            int[] r = requests[i];
            int u = r[0];
            int v = r[1];

            int pu = set.getparent(u);
            int pv = set.getparent(v);

            // Already in the same component
            if(pu == pv) {
                out[i] = true;
                continue;
            }

            // Check if merging violates a restriction
            if(dfs(set, pv, set.set.get(pu))) {
                set.merge(u, v);
                out[i] = true;
            } else {
                out[i] = false;
            }
        }

        return out;
    }

    public boolean dfs(DSU dsu, int tp, HashSet<Integer> set) {
        for(int i = 0 ; i < dsu.parent.length ; i++) {
            if(dsu.getparent(i) == tp && set.contains(i)) {
                return false;
            }
        }

        return true;
    }

    class DSU {
        int[] parent;
        int[] size;
        List<HashSet<Integer>> set;

        public DSU(int n, List<HashSet<Integer>> set) {
            parent = new int[n];
            size = new int[n];
            this.set = set;

            for(int i = 0 ; i < n ; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        public int getparent(int a) {
            if(parent[a] == a) {
                return a;
            }

            return parent[a] = getparent(parent[a]);
        }

        public void merge(int a, int b) {
            int pa = getparent(a);
            int pb = getparent(b);

            if(pa == pb) return;

            if(size[pa] >= size[pb]) {
                parent[pb] = pa;
                size[pa] += size[pb];

                for(int i : set.get(pb)) {
                    set.get(pa).add(i);
                }

            } else {
                parent[pa] = pb;
                size[pb] += size[pa];

                for(int i : set.get(pa)) {
                    set.get(pb).add(i);
                }
            }
        }
    }
}