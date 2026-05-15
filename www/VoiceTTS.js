var exec = require('cordova/exec');

var VoiceTTS = {
    SPEAKER: {
        JIAJIA: 'jiajia',
        NANNAN: 'nannan',
        XIAOFENG: 'xiaofeng',
        XIAOKUN: 'xiaokun',
        XIAOLIN: 'xiaolin',
        XIAOMEI: 'xiaomei',
        XIAOQIAN: 'xiaoqian',
        XIAOQIANG: 'xiaoqiang',
        XIAORONG: 'xiaorong',
        XIAOYAN: 'xiaoyan'
    },

    init: function(speaker, rate, pitch, successCallback, errorCallback) {
        var args = [];
        if (speaker) args.push(speaker);
        if (rate !== undefined) args.push(rate);
        if (pitch !== undefined) args.push(pitch);
        
        exec(
            successCallback || function() {},
            errorCallback || function() {},
            'VoiceTTS',
            'init',
            args
        );
    },

    speak: function(text, successCallback, errorCallback) {
        exec(
            successCallback || function() {},
            errorCallback || function() {},
            'VoiceTTS',
            'speak',
            [text]
        );
    },

    stop: function(successCallback, errorCallback) {
        exec(
            successCallback || function() {},
            errorCallback || function() {},
            'VoiceTTS',
            'stop',
            []
        );
    },

    stopAndSpeak: function(text, successCallback, errorCallback) {
        exec(
            successCallback || function() {},
            errorCallback || function() {},
            'VoiceTTS',
            'stopAndSpeak',
            [text]
        );
    },

    isSpeaking: function(successCallback, errorCallback) {
        exec(
            function(result) {
                if (successCallback) {
                    successCallback(result === 'true');
                }
            },
            errorCallback || function() {},
            'VoiceTTS',
            'isSpeaking',
            []
        );
    },

    release: function(successCallback, errorCallback) {
        exec(
            successCallback || function() {},
            errorCallback || function() {},
            'VoiceTTS',
            'release',
            []
        );
    },

    setRate: function(rate, successCallback, errorCallback) {
        exec(
            successCallback || function() {},
            errorCallback || function() {},
            'VoiceTTS',
            'setRate',
            [rate]
        );
    },

    setPitch: function(pitch, successCallback, errorCallback) {
        exec(
            successCallback || function() {},
            errorCallback || function() {},
            'VoiceTTS',
            'setPitch',
            [pitch]
        );
    }
};

module.exports = VoiceTTS;