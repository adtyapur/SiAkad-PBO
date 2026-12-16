<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><c:set var="judul" value="Beranda"/>
<%@ include file="kepala.jspf" %>
<p class="eyebrow"><c:out value="${aktor.peran.label}"/></p>
<h1>Halo, <c:out value="${aktor.nama}"/>.</h1>
<div class="cards">
  <c:if test="${aktor.peran ne 'DOSEN'}"><a href="<c:url value='/krs'/>"><strong>Kartu Rencana Studi</strong><span>Pilih semester, buka KRS, dan periksa jumlah SKS.</span></a>
  </c:if>
  <c:if test="${aktor.peran eq 'MAHASISWA'}"><a href="<c:url value='/rekap'/>"><strong>Hasil studi</strong><span>Lihat nilai mata kuliah dan IPS semester.</span></a>
  </c:if>
  <c:if test="${aktor.peran eq 'DOSEN'}"><a href="<c:url value='/nilai'/>"><strong>Nilai peserta</strong><span>Buka daftar mata kuliah yang diampu dan catat nilai peserta.</span></a>
  </c:if>
  <c:if test="${aktor.peran eq 'PENGURUS_AKADEMIK'}"><a href="<c:url value='/akademik'/>"><strong>Data pengguna</strong><span>Kelola profil dan terbitkan kode aktivasi.</span></a>
    <a href="<c:url value='/akademik?tab=katalog'/>"><strong>Katalog mata kuliah</strong><span>Atur data mata kuliah, SKS, dan dosen pengampu.</span></a>
  </c:if>
</div>
<%@ include file="kaki.jspf" %>
