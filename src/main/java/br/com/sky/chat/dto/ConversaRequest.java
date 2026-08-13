package br.com.sky.chat.dto;

public class ConversaRequest {
    private Long usuarioDestinoId;

    public ConversaRequest() {}

    public Long getUsuarioDestinoId() {
        return usuarioDestinoId;
    }

    public void setUsuarioDestinoId(Long usuarioDestinoId) {
        this.usuarioDestinoId = usuarioDestinoId;
    }
}