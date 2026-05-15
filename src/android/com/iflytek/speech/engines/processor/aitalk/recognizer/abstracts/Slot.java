package com.iflytek.speech.engines.processor.aitalk.recognizer.abstracts;

import java.util.LinkedList;

public class Slot {
    public int mConfidence;
    public int mItemCount;
    public int[] mItemIds;
    public LinkedList<String> mItemTestsList;
    public String[] mItemTexts;
    public String mSlotName;
    public int mSlotType;

    public Slot(String slotName, int slotType, int itemCount, int[] itemIds, String[] itemTexts, LinkedList<String> itemTestsList, int confidence) {
        this.mSlotName = slotName;
        this.mSlotType = slotType;
        this.mItemCount = itemCount;
        this.mItemIds = itemIds;
        this.mItemTexts = itemTexts;
        this.mItemTestsList = itemTestsList;
        this.mConfidence = confidence;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[Slot: ");
        sb.append(this.mSlotName);
        sb.append(", Type: ");
        sb.append(this.mSlotType);
        sb.append(", Count: ");
        sb.append(this.mItemCount);
        sb.append(", Confidence: ");
        sb.append(this.mConfidence);
        sb.append("]");
        return sb.toString();
    }
}