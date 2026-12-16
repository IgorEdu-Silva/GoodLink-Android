package com.example.goodlink.infrastructure.firebase.forum.dto;

import com.example.goodlink.core.domain.model.forum.RepositoryItem;
import com.google.firebase.firestore.PropertyName;

public class RepositoryDocument {
    private String title;
    private String description;
    private String channelName;
    private String iframe;
    private String channelUrl;
    private String category;
    private String userId;
    private String publishedAt;

    public RepositoryDocument() {}

    public static RepositoryDocument from(RepositoryItem item) {
        RepositoryDocument doc = new RepositoryDocument();
        doc.setTitle(item.title());
        doc.setDescription(item.description());
        doc.setChannelName(item.channelName());
        doc.setIframe(item.embedUrl());
        doc.setChannelUrl(item.channelUrl());
        doc.setCategory(item.category());
        doc.setUserId(item.authorUserId());
        doc.setPublishedAt(item.publishedAt());
        return doc;
    }

    @PropertyName("titulo")
    public String getTitle() { return title; }
    @PropertyName("titulo")
    public void setTitle(String title) { this.title = title; }

    @PropertyName("descricao")
    public String getDescription() { return description; }
    @PropertyName("descricao")
    public void setDescription(String description) { this.description = description; }

    @PropertyName("nomeCanal")
    public String getChannelName() { return channelName; }
    @PropertyName("nomeCanal")
    public void setChannelName(String channelName) { this.channelName = channelName; }

    public String getIframe() { return iframe; }
    public void setIframe(String iframe) { this.iframe = iframe; }

    @PropertyName("urlCanal")
    public String getChannelUrl() { return channelUrl; }
    @PropertyName("urlCanal")
    public void setChannelUrl(String channelUrl) { this.channelUrl = channelUrl; }

    @PropertyName("categoria")
    public String getCategory() { return category; }
    @PropertyName("categoria")
    public void setCategory(String category) { this.category = category; }

    @PropertyName("nomeUsuario")
    public String getUserId() { return userId; }
    @PropertyName("nomeUsuario")
    public void setUserId(String userId) { this.userId = userId; }

    @PropertyName("dataPub")
    public String getPublishedAt() { return publishedAt; }
    @PropertyName("dataPub")
    public void setPublishedAt(String publishedAt) { this.publishedAt = publishedAt; }
}
