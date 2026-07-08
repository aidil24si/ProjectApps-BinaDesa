package com.example.projectapps.favorite;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "forum_messages")
public class ForumMessageEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String senderName;
    private String topic;
    private String messageText;
    private long timestamp;
    private String status; // e.g. "Pending", "Dijawab Karang Taruna"

    public ForumMessageEntity(String senderName, String topic, String messageText, long timestamp, String status) {
        this.senderName = senderName;
        this.topic = topic;
        this.messageText = messageText;
        this.timestamp = timestamp;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getMessageText() { return messageText; }
    public void setMessageText(String messageText) { this.messageText = messageText; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
