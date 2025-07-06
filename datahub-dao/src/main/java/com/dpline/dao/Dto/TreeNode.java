package com.dpline.dao.Dto;

import com.dpline.common.enums.CategoryType;

import java.util.List;
import java.util.Objects;

/**
 * 树形节点数据传输对象
 * 用于前端树形组件的数据结构
 * 
 * @author DataHub Team
 * @since 2024-01-01
 */
public class TreeNode {
    
    /**
     * 节点唯一标识
     */
    private String id;
    
    /**
     * 节点显示名称
     */
    private String label;
    
    /**
     * 节点类型：catalog、database、category、table、view
     */
    private String type;

    /**
     * 子节点列表
     */
    private List<TreeNode> children;

    /**
     * Catalog 类型，用于区分是内部catalog还是外部catalog
     */
    private String catalogType;

    private String catalog;

    private String database;

    private String category;
    
    /**
     * 是否为叶子节点（用于懒加载）
     */
    private Boolean isLeaf;
    
    // ==================== 构造方法 ====================
    
    /**
     * 无参构造方法
     */
    public TreeNode() {}
    
    /**
     * 基础构造方法
     */
    public TreeNode(String id, String label, String type) {
        this.id = id;
        this.label = label;
        this.type = type;
    }
    
    /**
     * 完整构造方法
     */
    public TreeNode(String id, String label, String type, Boolean isLeaf) {
        this.id = id;
        this.label = label;
        this.type = type;
        this.isLeaf = isLeaf;
    }
    
    // ==================== 静态工厂方法 ====================
    
    /**
     * 创建catalog节点
     */
    public static TreeNode createCatalogNode(String catalogName,String catalogType) {
        TreeNode catalog = new TreeNode("catalog-" + catalogName, catalogName, "catalog", false);
        catalog.setCatalogType(catalogType);
        return catalog;
    }
    
    /**
     * 创建database节点
     */
    public static TreeNode createDatabaseNode(String catalog,String databaseName) {
        TreeNode node = new TreeNode("database-" + databaseName, databaseName, "database", false);
        node.setCatalog(catalog);
        return node;
    }
    
    /**
     * 创建分类节点（表分类或视图分类）
     */
    public static TreeNode createCategoryNode(String catalog,CategoryType categoryType, String database) {
        TreeNode node = new TreeNode("category-" + database + "-" + categoryType.getType(), categoryType.getLabel(), "category", false);
        node.setCatalog(catalog);
        node.setDatabase(database);
        return node;
    }
    
    /**
     * 创建表节点
     */
    public static TreeNode createTableNode(String catalog,String database,String catalogType,String tableName) {
        TreeNode node = new TreeNode("table-" + tableName, tableName, "table", true);
        node.setCatalog(catalog);
        node.setDatabase(database);
        node.setCategory(catalogType);
        return node;
    }
    
    /**
     * 创建视图节点
     */
    public static TreeNode createViewNode(String catalog,String database,String catalogType,String viewName) {
        TreeNode node = new TreeNode("view-" + viewName, viewName, "view", true);
        node.setCatalog(catalog);
        node.setDatabase(database);
        node.setCategory(catalogType);
        return node;
    }
    
    // ==================== Getter/Setter 方法 ====================
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getLabel() {
        return label;
    }
    
    public void setLabel(String label) {
        this.label = label;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public List<TreeNode> getChildren() {
        return children;
    }
    
    public void setChildren(List<TreeNode> children) {
        this.children = children;
    }


    
    // ==================== toString、equals、hashCode ====================
    

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TreeNode treeNode = (TreeNode) o;
        return Objects.equals(id, treeNode.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public String getCatalogType() {
        return catalogType;
    }

    public void setCatalogType(String catalogType) {
        this.catalogType = catalogType;
    }

    public Boolean getIsLeaf() {
        return isLeaf;
    }

    public void setIsLeaf(Boolean isLeaf) {
        this.isLeaf = isLeaf;
    }

    public String getCatalog() {
        return catalog;
    }

    public void setCatalog(String catalog) {
        this.catalog = catalog;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}