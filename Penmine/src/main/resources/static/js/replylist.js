function search(){
    let cate = $('#cate').val();
    var opt = $('#opt').val();
    var keyword = $('#search').val();

    location.href = '/board/search/?cate=' + cate + '&opt=' + opt + '&keyword=' + keyword;
}