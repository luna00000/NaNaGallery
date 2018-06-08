package com.netease.snailreader.service.readtime.impl.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.StringEnum;

public enum FreeLocationType implements StringEnum{

	GPS("gps","gps免费看"),
	WIFI("wifi","wifi免费看");
	
	private String type;
	private String description;
	
	private FreeLocationType(String type, String description) {
		this.type = type;
		this.description = description;
	}
	public String getDescription() {
		return description;
	}
	@Override
	@JsonValue
	public String getStringValue() {
		return type;
	}
	@Override
	public boolean isNull() {
		return false;
	}
}
