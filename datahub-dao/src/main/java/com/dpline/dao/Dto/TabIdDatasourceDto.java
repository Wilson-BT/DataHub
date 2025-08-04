package com.dpline.dao.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TabIdDatasourceDto implements Serializable{

    private List<String> tabIds;

    private Long dataSourceId;

}
