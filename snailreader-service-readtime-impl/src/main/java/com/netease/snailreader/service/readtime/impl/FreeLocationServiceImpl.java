package com.netease.snailreader.service.readtime.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.FreeLocationService;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.impl.business.service.FreeLocationOriService;

@Service
public class FreeLocationServiceImpl implements FreeLocationService{

	@Autowired
	private FreeLocationOriService freeLocationService;
	
	@Override
	public List<FreeLocation> getLocations() {
		return freeLocationService.getLocations();
	}

}
