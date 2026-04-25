package com.familyleague.result.service;

import com.familyleague.result.dto.MatchResultDto;
import com.familyleague.result.dto.PublishResultRequest;

public interface ResultService {
    MatchResultDto publishResult(PublishResultRequest request);
    MatchResultDto getResultByMatch(Long matchId);
}
