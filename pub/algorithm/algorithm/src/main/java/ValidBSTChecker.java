class TreeNode {
    int val;
    TreeNode left;
    TreeNode right;

    TreeNode(int x) {
        val = x;
    }
}

public class ValidBSTChecker {

    public static boolean isValidBST(TreeNode root) {
        return checkBST(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private static boolean checkBST(TreeNode node, long minVal, long maxVal) {
        if (node == null) {
            return true;
        }
        if (node.val <= minVal || node.val >= maxVal) {
            return false;
        }
        return checkBST(node.left, minVal, node.val) && checkBST(node.right, node.val, maxVal);
    }

    public static void main(String[] args) {
        // 构建测试用例的二叉树
        TreeNode root = new TreeNode(4);
        root.left = new TreeNode(2);
        root.left.right = new TreeNode(3);
        root.right = new TreeNode(6);

        // 测试
        System.out.println(isValidBST(root)); // 应输出 true
    }
}
