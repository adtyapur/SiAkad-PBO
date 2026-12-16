<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><c:set var="judul" value="Permintaan belum berhasil"/>
<%@ include file="kepala.jspf" %>
<section class="auth">
  <h1>Permintaan belum berhasil</h1><p role="alert"><c:out value="${alasan}"/></p>
  <a href="${fn:escapeXml(pageContext.request.contextPath)}${fn:escapeXml(kembaliKe)}">Kembali ke halaman</a>
  <a href="<c:url value='/app'/>">Beranda</a>
</section>
<%@ include file="kaki.jspf" %>
