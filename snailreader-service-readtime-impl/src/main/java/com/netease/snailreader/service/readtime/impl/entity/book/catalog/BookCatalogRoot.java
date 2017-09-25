package com.netease.snailreader.service.readtime.impl.entity.book.catalog;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author baizhichao
 */
public class BookCatalogRoot implements Serializable {
    public static final Logger logger = LoggerFactory.getLogger(BookCatalogRoot.class);

    private static final long serialVersionUID = -1972967820035907493L;

    private List<BookCatalogNode> nodeList;

    private LinkedHashMap<Long, BookCatalogNode> nodeMap;

    // 记录章节之前的所有字数
    private HashMap<Long, Integer> prevWordCountMap;

    private int wordCount;

    public BookCatalogRoot() {
        this(new ArrayList<BookCatalogNode>());
    }

    public BookCatalogRoot(List<BookCatalogNode> nodeList) {
        this.nodeList = nodeList;
        this.nodeMap = new LinkedHashMap<>();
        this.prevWordCountMap = new HashMap<>();
        this.wordCount = 0;
        for (BookCatalogNode node : nodeList) {
            loadNode(node);
        }
    }

    private void loadNode(BookCatalogNode node) {
        nodeMap.put(node.getArticleId(), node);
        prevWordCountMap.put(node.getArticleId(), wordCount);
        wordCount += node.getWordCount();
        for (BookCatalogNode child : node.getChildren()) {
            loadNode(child);
        }
    }

    /**
     * 获得全书的字数偏移
     *
     * @param articleId     章节id
     * @param articleOffset 章节内的字数偏移
     */
    public int getWordOffset(long articleId, int articleOffset) {
        BookCatalogNode node = nodeMap.get(articleId);
        if (node == null) {
            return 0;
        }

        if (articleOffset > node.getWordCount()) { // 章节内字数偏移溢出
            logger.warn("article offset overflow! articleId: {}, articleOffset: {}", articleId, articleOffset);
            articleOffset = node.getWordCount();
        }
        return prevWordCountMap.get(articleId) + articleOffset;
    }

    /**
     * 根据章节内的百分比计算全书的百分比
     *
     * @param articleId      章节id
     * @param articlePercent 章节内的百分比
     */
    public float getBookPercent(long articleId, float articlePercent) {
        BookCatalogNode node = nodeMap.get(articleId);
        if (node == null) {
            return 0;
        }
        int prevWordCount = prevWordCountMap.get(articleId);
        return (prevWordCount + articlePercent * node.getWordCount()) / wordCount;
    }

    public List<BookCatalogNode> getNodeList() {
        return nodeList;
    }

    public void setNodeList(List<BookCatalogNode> nodeList) {
        this.nodeList = nodeList;
    }

    public LinkedHashMap<Long, BookCatalogNode> getNodeMap() {
        return nodeMap;
    }

    public void setNodeMap(LinkedHashMap<Long, BookCatalogNode> nodeMap) {
        this.nodeMap = nodeMap;
    }

    public HashMap<Long, Integer> getPrevWordCountMap() {
        return prevWordCountMap;
    }

    public void setPrevWordCountMap(HashMap<Long, Integer> prevWordCountMap) {
        this.prevWordCountMap = prevWordCountMap;
    }

    public int getWordCount() {
        return wordCount;
    }

    public void setWordCount(int wordCount) {
        this.wordCount = wordCount;
    }
}
