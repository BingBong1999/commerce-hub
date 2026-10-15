package com.commercehub.waiting.domain;

public enum WaitingStatus {
    /* 대기열에 등록되어 기다리고 있는 중인 상태 */
    WAITING,
    /* 사용자가 특정 ACTION을 완료한 후의 상태 */
    COMPLETED,
    /* 사용자가 대기열 입장 허용을 받은 상태 */
    ACCEPTED
}