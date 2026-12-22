package com.koraxdd.requestlab.request;

import com.koraxdd.requestlab.collection.RequestCollection;
import com.koraxdd.requestlab.execute.enums.RequestMethod;
import com.koraxdd.requestlab.request.dto.HeaderRow;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "saved_requests")
public class SavedRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "collection_id", nullable = false)
    private RequestCollection collection;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private RequestMethod method;

    @Column(nullable = false)
    private String url;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<HeaderRow> headers;

    @Column(columnDefinition = "text")
    private String body;

    public SavedRequest(RequestCollection collection, String name, RequestMethod method, String url,
                        List<HeaderRow> headers, String body) {
        this.collection = collection;
        this.name = name;
        this.method = method;
        this.url = url;
        this.headers = headers != null ? new ArrayList<>(headers) : new ArrayList<>();
        this.body = body;
    }

    protected SavedRequest() {
    }

    public UUID getId() {
        return id;
    }

    public RequestCollection getCollection() {
        return collection;
    }

    public String getName() {
        return name;
    }

    public RequestMethod getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    public List<HeaderRow> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMethod(RequestMethod method) {
        this.method = method;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setHeaders(List<HeaderRow> headers) {
        this.headers = headers;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
