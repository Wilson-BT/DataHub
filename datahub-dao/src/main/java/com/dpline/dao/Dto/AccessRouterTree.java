package com.dpline.dao.Dto;

import lombok.Data;

import java.util.List;

@Data
public class AccessRouterTree {

    private Long elementId;

    /**
     * english elementName
     */
    private String elementEnName;

    /**
     * chinese element name
     */
    private String elementCnPath;

    /**
     * if leaf node or not
     */
    private int leafType;

    /**
     * child tree
     */
    private List<AccessRouterTree> childElements;


}
